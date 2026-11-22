package com.farr.fakewhatsapp;

import android.os.*;import android.view.*;import android.widget.*;import androidx.appcompat.app.AppCompatActivity;import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;import org.json.*;import java.util.*;

/** Educational chat: Supabase auth, contacts, conversations and message polling. */
public class MainActivity extends AppCompatActivity {
 private final Api api=new Api();private final Handler handler=new Handler(Looper.getMainLooper());
 private TextView status,chatTitle;private EditText email,password,search,messageInput;
 private View chatArea,authButtons;private TextAdapter contactAdapter,messageAdapter;
 private JSONArray contacts=new JSONArray();private String userId="",accessToken="",recipientId="",conversationId="";
 private final Runnable poll=new Runnable(){@Override public void run(){if(!conversationId.isEmpty())loadMessages();handler.postDelayed(this,3500);}};
 @Override public void onCreate(Bundle saved){super.onCreate(saved);setContentView(R.layout.activity_main);
  status=findViewById(R.id.status);chatTitle=findViewById(R.id.chatTitle);email=findViewById(R.id.email);password=findViewById(R.id.password);search=findViewById(R.id.search);messageInput=findViewById(R.id.messageInput);
  chatArea=findViewById(R.id.chatArea);authButtons=findViewById(R.id.authButtons);
  RecyclerView contactsView=findViewById(R.id.contacts),messagesView=findViewById(R.id.messages);
  contactsView.setLayoutManager(new LinearLayoutManager(this));messagesView.setLayoutManager(new LinearLayoutManager(this));
  contactAdapter=new TextAdapter(this::selectContact);messageAdapter=new TextAdapter(null);contactsView.setAdapter(contactAdapter);messagesView.setAdapter(messageAdapter);
  findViewById(R.id.login).setOnClickListener(v->authenticate(false));findViewById(R.id.register).setOnClickListener(v->authenticate(true));findViewById(R.id.recover).setOnClickListener(v->recover());
  findViewById(R.id.refresh).setOnClickListener(v->loadContacts());findViewById(R.id.send).setOnClickListener(v->send());findViewById(R.id.logout).setOnClickListener(v->logout());
  handler.postDelayed(poll,3500);
 }
 private void showError(String err){status.setText(err==null?"Listo":err);}
 private JSONObject data(String... kv){JSONObject o=new JSONObject();try{for(int i=0;i<kv.length;i+=2)o.put(kv[i],kv[i+1]);}catch(Exception ignored){}return o;}
 private void authenticate(boolean signup){String mail=email.getText().toString().trim(),pass=password.getText().toString();if(mail.isEmpty()||pass.length()<6){showError("Escribe correo y contraseña de mínimo 6 caracteres");return;}
  String endpoint=signup?"/auth/v1/signup":"/auth/v1/token?grant_type=password";
  api.request("POST",endpoint,data("email",mail,"password",pass),(rows,obj,err)->{
   if(err!=null){showError(err);return;}
   String token=obj==null?"":obj.optString("access_token");
   if(token.isEmpty()){showError("Registro solicitado. Revisa tu correo y confirma la cuenta si Supabase lo requiere; después inicia sesión.");return;}
   accessToken=token;api.setToken(token);JSONObject u=obj.optJSONObject("user");userId=u==null?"":u.optString("id");
   if(userId.isEmpty()){showError("No se recibió el identificador de usuario");return;}
   getSharedPreferences("session",MODE_PRIVATE).edit().putString("token",token).putString("uid",userId).apply();
   signedIn();
  });
 }
 private void signedIn(){email.setVisibility(View.GONE);password.setVisibility(View.GONE);authButtons.setVisibility(View.GONE);chatArea.setVisibility(View.VISIBLE);showError("Sesión iniciada");
  api.request("POST","/rest/v1/perfiles?on_conflict=id",data("id",userId,"nombre",email.getText().toString().split("@")[0]),(r,o,e)->{if(e!=null)showError("Perfil: "+e);});loadContacts();}
 private void recover(){String mail=email.getText().toString().trim();if(mail.isEmpty()){showError("Escribe tu correo");return;}api.request("POST","/auth/v1/recover",data("email",mail),(r,o,e)->showError(e==null?"Si existe la cuenta, recibirás instrucciones por correo":e));}
 private void loadContacts(){String term=search.getText().toString().trim();String filter=term.isEmpty()?"":"&nombre=ilike."+Api.encode("*"+term+"*");
  api.request("GET","/rest/v1/perfiles?select=id,nombre&order=nombre.asc"+filter,null,(rows,obj,err)->{
   if(err!=null){showError(err);return;}contacts=rows==null?new JSONArray():rows;List<String> names=new ArrayList<>();JSONArray visible=new JSONArray();
   for(int i=0;i<contacts.length();i++){JSONObject item=contacts.optJSONObject(i);if(item!=null&&!userId.equals(item.optString("id"))){names.add("👤 "+item.optString("nombre","Usuario"));visible.put(item);}}
   contacts=visible;contactAdapter.update(names);
  });
 }
 private void selectContact(int i){JSONObject item=contacts.optJSONObject(i);if(item==null)return;recipientId=item.optString("id");conversationId="";chatTitle.setText("Chat con "+item.optString("nombre"));messageAdapter.update(new ArrayList<>());
  api.request("POST","/rest/v1/rpc/iniciar_conversacion",data("otro_usuario",recipientId),(rows,obj,err)->{
   if(err!=null){showError("No se pudo iniciar conversación: "+err);return;}
   conversationId=obj==null?"":obj.optString("id");if(conversationId.isEmpty()&&obj!=null)conversationId=obj.optString("iniciar_conversacion");
   if(conversationId.isEmpty()){showError("No se recibió el ID de conversación");return;}loadMessages();
  });
 }
 private void loadMessages(){String id=conversationId;if(id.isEmpty())return;
  api.request("GET","/rest/v1/mensajes?select=id,emisor_id,contenido,creado_en,leido_en&conversacion_id=eq."+Api.encode(id)+"&order=creado_en.asc&limit=100",null,(rows,obj,err)->{
   if(!id.equals(conversationId))return;if(err!=null){showError(err);return;}
   List<String> lines=new ArrayList<>();if(rows!=null)for(int i=0;i<rows.length();i++){JSONObject m=rows.optJSONObject(i);if(m==null)continue;boolean own=userId.equals(m.optString("emisor_id"));
    lines.add((own?"Tú: ":"Contacto: ")+m.optString("contenido")+(own?(m.isNull("leido_en")?"  ✓":"  ✓✓"):""));}
   messageAdapter.update(lines);
   api.request("POST","/rest/v1/rpc/marcar_leidos",data("chat_id",id),(a,b,e)->{});
  });
 }
 private void send(){if(conversationId.isEmpty()){showError("Selecciona un contacto");return;}String msg=messageInput.getText().toString().trim();if(msg.isEmpty())return;
  api.request("POST","/rest/v1/mensajes",data("conversacion_id",conversationId,"emisor_id",userId,"contenido",msg),(rows,obj,err)->{
   if(err!=null){showError(err);return;}messageInput.setText("");loadMessages();
  });
 }
 private void logout(){api.request("POST","/auth/v1/logout",null,(r,o,e)->{});getSharedPreferences("session",MODE_PRIVATE).edit().clear().apply();api.setToken("");accessToken="";userId="";recipientId="";conversationId="";
  chatArea.setVisibility(View.GONE);email.setVisibility(View.VISIBLE);password.setVisibility(View.VISIBLE);authButtons.setVisibility(View.VISIBLE);showError("Sesión cerrada");}
 @Override protected void onDestroy(){handler.removeCallbacks(poll);super.onDestroy();}
}
