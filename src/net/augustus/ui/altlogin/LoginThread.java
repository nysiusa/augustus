package net.augustus.ui.altlogin;

import com.mojang.authlib.Agent;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import com.mojang.authlib.yggdrasil.YggdrasilUserAuthentication;
import java.awt.Color;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.json.JSONObject;

import fr.litarvan.openauth.microsoft.MicrosoftAuthResult;
import fr.litarvan.openauth.microsoft.MicrosoftAuthenticationException;
import fr.litarvan.openauth.microsoft.MicrosoftAuthenticator;
import net.augustus.Augustus;
import net.augustus.ui.augustusmanager.AugustusSounds;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.sound.SoundUtil;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Session;

public class LoginThread extends Thread implements MC {
   private final boolean isBrowser;
   private String username;
   private String password;
   private Color color = Color.green;
   private String status = "";
   private boolean gen;

   public LoginThread(String username, String password, boolean isGen, boolean isBrowser) {
      super("Login Thread");
      this.username = username;
      this.password = password;
      this.gen = isGen;
      this.isBrowser = isBrowser;
   }

   public Session loginSession(String username, String password) {
      /*
      YggdrasilAuthenticationService service = new YggdrasilAuthenticationService(Proxy.NO_PROXY, "");
      YggdrasilUserAuthentication auth = (YggdrasilUserAuthentication)service.createUserAuthentication(Agent.MINECRAFT);
      auth.setUsername(username);
      auth.setPassword(password);

      try {
         auth.logIn();
         return new Session(auth.getSelectedProfile().getName(), auth.getSelectedProfile().getId().toString(), auth.getAuthenticatedToken(), "mojang");
      } catch (AuthenticationException var6) {
         var6.printStackTrace();
         return null;
      }
       */
      try {
         MicrosoftAuthenticator authenticator = new MicrosoftAuthenticator();
         MicrosoftAuthResult result = authenticator.loginWithCredentials(username, password);
         // Or using a webview: authenticator.loginWithWebView();
         // Or using refresh token: authenticator.loginWithRefreshToken("refresh token");
         // Or using your own way: authenticator.loginWithTokens("access token", "refresh token");
         return new Session(result.getProfile().getName(), result.getProfile().getId(), result.getAccessToken(), "microsoft");
         //System.out.printf("Logged in with '%s'%n", result.getProfile().getName());
      } catch (Exception e) {
         e.printStackTrace();
      }
      return null;
   }

   @Override
   public void run() {
      super.run();
      if(isBrowser) {
         this.status = "Requesting Microsoft code...";
         this.color = Color.yellow;

         try {
            String clientId = "000000004C12AE6F";
            String scope = "service::user.auth.xboxlive.com::MBI_SSL";

            // 1. Request device code
            URL connectUrl = new URL("https://login.live.com/oauth20_connect.srf");
            HttpURLConnection conn = (HttpURLConnection) connectUrl.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

            String postData = "client_id=" + clientId + "&scope=" + URLEncoder.encode(scope, "UTF-8") + "&response_type=device_code";
            try (OutputStream os = conn.getOutputStream()) {
               os.write(postData.getBytes(StandardCharsets.UTF_8));
            }

            if (conn.getResponseCode() != 200) {
               this.status = "Failed to connect to Microsoft!";
               this.color = Color.red;
               return;
            }

            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
               sb.append(line);
            }
            in.close();

            JSONObject json = new JSONObject(sb.toString());
            String userCode = json.getString("user_code");
            String deviceCode = json.getString("device_code");
            int interval = json.optInt("interval", 5);
            int expiresIn = json.optInt("expires_in", 900);

            // Copy code to system clipboard
            try {
               java.awt.datatransfer.StringSelection selection = new java.awt.datatransfer.StringSelection(userCode);
               java.awt.Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, selection);
            } catch (Throwable ignored) {}

            this.status = "Code: " + userCode + " (copied!). Confirm in Firefox...";
            this.color = Color.cyan;

            // Open Firefox with user code pre-filled
            String browserUrl = "https://www.microsoft.com/link?otc=" + userCode;
            try {
               if (java.awt.Desktop.isDesktopSupported() && java.awt.Desktop.getDesktop().isSupported(java.awt.Desktop.Action.BROWSE)) {
                  java.awt.Desktop.getDesktop().browse(new java.net.URI(browserUrl));
               } else {
                  Runtime.getRuntime().exec(new String[]{"xdg-open", browserUrl});
               }
            } catch (Throwable t) {
               try {
                  Runtime.getRuntime().exec(new String[]{"xdg-open", browserUrl});
               } catch (Throwable ignored) {}
            }

            // 2. Poll Microsoft for confirmation
            long expireTime = System.currentTimeMillis() + (expiresIn * 1000L);
            String accessToken = null;
            String refreshToken = null;

            while (System.currentTimeMillis() < expireTime) {
               Thread.sleep(interval * 1000L);

               URL tokenUrl = new URL("https://login.live.com/oauth20_token.srf");
               HttpURLConnection tokenConn = (HttpURLConnection) tokenUrl.openConnection();
               tokenConn.setRequestMethod("POST");
               tokenConn.setDoOutput(true);
               tokenConn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

               String tokenData = "client_id=" + clientId + "&device_code=" + deviceCode + "&grant_type=urn:ietf:params:oauth:grant-type:device_code";
               try (OutputStream os = tokenConn.getOutputStream()) {
                  os.write(tokenData.getBytes(StandardCharsets.UTF_8));
               }

               int code = tokenConn.getResponseCode();
               if (code == 200) {
                  BufferedReader tokenIn = new BufferedReader(new InputStreamReader(tokenConn.getInputStream()));
                  StringBuilder tokenSb = new StringBuilder();
                  String tLine;
                  while ((tLine = tokenIn.readLine()) != null) {
                     tokenSb.append(tLine);
                  }
                  tokenIn.close();

                  JSONObject tokenJson = new JSONObject(tokenSb.toString());
                  accessToken = tokenJson.getString("access_token");
                  refreshToken = tokenJson.optString("refresh_token", null);
                  break;
               } else {
                  BufferedReader errIn = new BufferedReader(new InputStreamReader(tokenConn.getErrorStream()));
                  StringBuilder errSb = new StringBuilder();
                  String eLine;
                  while ((eLine = errIn.readLine()) != null) {
                     errSb.append(eLine);
                  }
                  errIn.close();

                  JSONObject errJson = new JSONObject(errSb.toString());
                  String err = errJson.optString("error", "");
                  if ("authorization_pending".equals(err)) {
                     continue;
                  } else {
                     this.status = "Auth error: " + err;
                     this.color = Color.red;
                     return;
                  }
               }
            }

            if (accessToken != null) {
               this.status = "Finalizing Minecraft login...";
               MicrosoftAuthenticator authenticator = new MicrosoftAuthenticator();
               MicrosoftAuthResult result = authenticator.loginWithTokens(new fr.litarvan.openauth.microsoft.AuthTokens(accessToken, refreshToken));
               mc.setSession(new Session(result.getProfile().getName(), result.getProfile().getId(), result.getAccessToken(), "microsoft"));
               this.status = "Logged in! (" + mc.getSession().getUsername() + ")";
               this.color = Color.green;
               this.loginSuccessSound();
               return;
            } else {
               this.status = "Login timed out!";
               this.color = Color.red;
               return;
            }
         } catch (Throwable t) {
            t.printStackTrace();
            this.status = "Login failed: " + t.getMessage();
            this.color = Color.red;
            return;
         }
      }
      if(gen) {
         this.status = "Generated cracked alt - (" + this.username + ")";
         this.loginSuccessSound();
         mc.setSession(new Session(this.username, "", "", "mojang"));
         return;
      }
      if (this.password.equals("")) {
         if (this.username.contains(":")) {
            String[] s = this.username.split(":");
            this.username = s[0];
            this.password = s[1];
         } else if (!this.username.equals("")) {
            this.status = "Logged in - (" + this.username + ") Cracked Login";
            this.loginSuccessSound();
            mc.setSession(new Session(this.username, "", "", "mojang"));
            return;
         }
      }

      try {
         this.status = "Logging in...";
         this.color = Color.green;
         Session session = this.loginSession(this.username, this.password);
         if (session != null) {
            mc.setSession(session);
            this.status = "Logged in! (" + session.getUsername() + ")";
            this.color = Color.green;
            this.loginSuccessSound();
            List<String> lastAlts = Augustus.getInstance().getLastAlts();
            if (!lastAlts.contains(this.username + ":" + this.password)) {
               lastAlts.add(this.username + ":" + this.password);
               Augustus.getInstance().setLastAlts(lastAlts);
            }
         } else {
            this.color = Color.red;
            this.status = "Login Failed!";
            this.loginFailedSound();
         }
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }

   public Color getColor() {
      return this.color;
   }

   public String getStatus() {
      return this.status;
   }

   private void loginSuccessSound() {
      String var1 = AugustusSounds.currentSound;
      switch(var1) {
         case "Vanilla":
            mc.getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("gui.button.press"), 1.0F));
            break;
         case "Sigma":
            SoundUtil.play(SoundUtil.loginSuccessful);
      }
   }

   private void loginFailedSound() {
      String var1 = AugustusSounds.currentSound;
      switch(var1) {
         case "Vanilla":
            mc.getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("gui.button.press"), 1.0F));
            break;
         case "Sigma":
            SoundUtil.play(SoundUtil.loginFailed);
      }
   }
}
