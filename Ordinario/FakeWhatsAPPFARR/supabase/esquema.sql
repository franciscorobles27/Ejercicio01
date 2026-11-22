-- Ejecutar en SQL Editor de un proyecto Supabase propio.
-- El proyecto Android usa solo la clave PUBLICABLE, nunca service_role.
create extension if not exists pgcrypto;
create table if not exists public.perfiles (
 id uuid primary key references auth.users(id) on delete cascade,
 nombre text not null default 'Usuario', foto_url text,
 ultima_conexion timestamptz default now(), creado_en timestamptz default now());
create table if not exists public.dispositivos (
 id uuid primary key default gen_random_uuid(), usuario_id uuid not null references public.perfiles(id) on delete cascade,
 token_fcm text unique, plataforma text not null default 'android', actualizado_en timestamptz default now());
create table if not exists public.conversaciones (
 id uuid primary key default gen_random_uuid(), creado_en timestamptz not null default now());
create table if not exists public.conversaciones_miembros (
 conversacion_id uuid not null references public.conversaciones(id) on delete cascade,
 usuario_id uuid not null references public.perfiles(id) on delete cascade,
 primary key(conversacion_id,usuario_id));
create table if not exists public.mensajes (
 id uuid primary key default gen_random_uuid(), conversacion_id uuid not null references public.conversaciones(id) on delete cascade,
 emisor_id uuid not null references public.perfiles(id), contenido text not null check(length(contenido) between 1 and 4000),
 creado_en timestamptz not null default now(), leido_en timestamptz);
create index if not exists mensajes_chat_fecha on public.mensajes(conversacion_id,creado_en);
create index if not exists miembros_usuario on public.conversaciones_miembros(usuario_id);

alter table public.perfiles enable row level security;
alter table public.dispositivos enable row level security;
alter table public.conversaciones enable row level security;
alter table public.conversaciones_miembros enable row level security;
alter table public.mensajes enable row level security;

create policy "Perfiles visibles a usuarios" on public.perfiles for select to authenticated using(true);
create policy "Crear mi perfil" on public.perfiles for insert to authenticated with check(id=(select auth.uid()));
create policy "Editar mi perfil" on public.perfiles for update to authenticated using(id=(select auth.uid())) with check(id=(select auth.uid()));
create policy "Ver mis dispositivos" on public.dispositivos for select to authenticated using(usuario_id=(select auth.uid()));
create policy "Registrar mis dispositivos" on public.dispositivos for insert to authenticated with check(usuario_id=(select auth.uid()));
create policy "Actualizar mis dispositivos" on public.dispositivos for update to authenticated using(usuario_id=(select auth.uid())) with check(usuario_id=(select auth.uid()));

-- Consultas de miembros y conversaciones con autorización sin recursión RLS.
-- Función auxiliar SECURITY DEFINER en esquema privado y acceso limitado.
create schema if not exists private;
create or replace function private.es_miembro(cid uuid) returns boolean language sql stable security definer set search_path = '' as $$
 select exists(select 1 from public.conversaciones_miembros cm where cm.conversacion_id=cid and cm.usuario_id=(select auth.uid()));
$$;
revoke all on function private.es_miembro(uuid) from public;
grant usage on schema private to authenticated;
grant execute on function private.es_miembro(uuid) to authenticated;
create policy "Ver mis conversaciones" on public.conversaciones for select to authenticated using(private.es_miembro(id));
create policy "Ver mis miembros" on public.conversaciones_miembros for select to authenticated using(private.es_miembro(conversacion_id));
create policy "Leer mensajes propios del chat" on public.mensajes for select to authenticated using(private.es_miembro(conversacion_id));
create policy "Enviar solo como yo a mis chats" on public.mensajes for insert to authenticated
 with check(emisor_id=(select auth.uid()) and private.es_miembro(conversacion_id));
create policy "Marcar lectura mensajes ajenos" on public.mensajes for update to authenticated
 using(private.es_miembro(conversacion_id) and emisor_id<>(select auth.uid()))
 with check(private.es_miembro(conversacion_id) and emisor_id<>(select auth.uid()));

-- RPC crea una conversación individual entre dos usuarios autenticados o reutiliza una existente.
create or replace function public.iniciar_conversacion(otro_usuario uuid)
 returns jsonb language plpgsql security definer set search_path = '' as $$
declare cid uuid; yo uuid := auth.uid();
begin
 if yo is null or otro_usuario is null or otro_usuario=yo then raise exception 'Participantes inválidos'; end if;
 if not exists(select 1 from public.perfiles where id=otro_usuario) then raise exception 'Contacto inexistente'; end if;
 -- Serializa solicitudes simultáneas del mismo par para evitar chats duplicados.
 perform pg_advisory_xact_lock(hashtext(least(yo::text,otro_usuario::text)||greatest(yo::text,otro_usuario::text)));
 select c.id into cid from public.conversaciones c
 where (select count(*) from public.conversaciones_miembros m where m.conversacion_id=c.id)=2
 and exists(select 1 from public.conversaciones_miembros m where m.conversacion_id=c.id and m.usuario_id=yo)
 and exists(select 1 from public.conversaciones_miembros m where m.conversacion_id=c.id and m.usuario_id=otro_usuario)
 limit 1;
 if cid is null then
  insert into public.conversaciones default values returning id into cid;
  insert into public.conversaciones_miembros(conversacion_id,usuario_id) values(cid,yo),(cid,otro_usuario);
 end if;
 return jsonb_build_object('id',cid);
end;$$;
revoke all on function public.iniciar_conversacion(uuid) from public;
grant execute on function public.iniciar_conversacion(uuid) to authenticated;

create or replace function public.marcar_leidos(chat_id uuid)
 returns jsonb language plpgsql security invoker set search_path = '' as $$
begin
 if not private.es_miembro(chat_id) then raise exception 'Sin acceso'; end if;
 update public.mensajes set leido_en=now() where conversacion_id=chat_id and emisor_id<>auth.uid() and leido_en is null;
 return jsonb_build_object('ok',true);
end;$$;
revoke all on function public.marcar_leidos(uuid) from public;
grant execute on function public.marcar_leidos(uuid) to authenticated;

-- Permisos REST. RLS sigue siendo obligatorio para las filas.
grant usage on schema public to authenticated;
grant select,insert,update on public.perfiles to authenticated;
grant select,insert,update on public.dispositivos to authenticated;
grant select on public.conversaciones,public.conversaciones_miembros to authenticated;
grant select,insert on public.mensajes to authenticated;
grant update(leido_en) on public.mensajes to authenticated;
