package net.augustus.ui.altlogin;

import java.awt.Color;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.ProtocolException;
import java.net.URL;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.augustus.Augustus;
import net.augustus.ui.widgets.CustomButton;
import net.augustus.ui.widgets.CustomLoginButton;
import net.augustus.ui.widgets.PasswordTextField;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.Session;
import org.apache.commons.lang3.RandomStringUtils;
import org.json.JSONObject;
import fr.litarvan.openauth.microsoft.MicrosoftAuthenticator;
import fr.litarvan.openauth.microsoft.MicrosoftAuthResult;
import fr.litarvan.openauth.microsoft.AuthTokens;
import net.augustus.utils.sound.SoundUtil;

public class AltLogin extends GuiScreen {
   private String username;
   private String password;
   private GuiTextField emailTextField;
   private PasswordTextField passwordTextField;
   private String loginStatus = "Waiting...";
   private LoginThread loginThread;
   private int clickCounter;
   private GuiScreen parent;

   public AltLogin(GuiScreen parent) {
      this.parent = parent;
   }

   public GuiScreen start(GuiScreen parent) {
      this.parent = parent;
      return this;
   }

   @Override
   public void initGui() {
      super.initGui();
      this.clickCounter = Augustus.getInstance().getLastAlts().size() - 1;
      ScaledResolution sr = new ScaledResolution(this.mc);
      this.emailTextField = new GuiTextField(5, this.fontRendererObj, 5, 55, 200, 20);
      this.passwordTextField = new PasswordTextField(6, this.fontRendererObj, 5, 85, 200, 20);
      this.emailTextField.setMaxStringLength(1337);
      this.passwordTextField.setMaxStringLength(1337);
      this.buttonList.add(new GuiButton(1, 5, 135, 205, 20, "Login"));
      this.buttonList.add(new GuiButton(2, 5, 165, 100, 20, "Last Alt"));
      this.buttonList.add(new GuiButton(3, 110, 165, 100, 20, "Clipboard Login"));
      this.buttonList.add(new GuiButton(6, 5, 195, 100, 20, "Generate Cracked"));
      this.buttonList.add(new GuiButton(420, 110, 195, 100, 20, "Browser Login"));
      this.buttonList.add(new GuiButton(5, sr.getScaledWidth() - 100, sr.getScaledHeight() - 20, 100, 20, "Reset IP"));
      this.buttonList.add(new GuiButton(1337, sr.getScaledWidth() - 100, sr.getScaledHeight() - 42, 100, 20, "Token"));
   }

   @Override
   protected void actionPerformed(GuiButton button) throws IOException {
      if (button.id == 1) {
         this.buttonLogin();
      }

      if (button.id == 420) {
         this.browserLogin();
      }

      if (button.id == 2) {
         this.lastAlt();
      }

      if (button.id == 1337) {
         String clip = getClipboardString();
         if (clip == null || clip.trim().isEmpty()) {
            this.loginStatus = "Clipboard is empty!";
            return;
         }
         this.loginStatus = "Logging in with token...";
         new Thread(() -> {
            boolean success = loginToken(clip);
            if (success) {
               this.loginStatus = "Logged in! (" + mc.getSession().getUsername() + ")";
               this.clickCounter = Augustus.getInstance().getLastAlts().size() - 1;
               SoundUtil.play(SoundUtil.loginSuccessful);
            } else {
               this.loginStatus = "Invalid token or login failed!";
               SoundUtil.play(SoundUtil.loginFailed);
            }
         }).start();
      }

      if (button.id == 3) {
         this.clipBoardLogin();
      }

      if (button.id == 4) {
         this.mc.displayGuiScreen(this.parent);
      }

      if (button.id == 6) {
         String naem = "Gugustus_" + RandomStringUtils.random(10, "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ_0123456789");
         this.loginThread = new LoginThread(naem, "", true, false);
         this.loginThread.start();
      }

      if (button.id == 5) {
         try {
            File dir = new File(this.mc.mcDataDir, "gugustus");
            ProcessBuilder builder = new ProcessBuilder("wscript", "ip_changer_fritzbox.vbs");
            builder.directory(dir);
            builder.start();
         } catch (Exception var4) {
            var4.printStackTrace();
         }
      }
   }

   private void browserLogin() {
      this.loginThread = new LoginThread(this.username, this.password, false, true);
      this.loginThread.start();
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      super.drawBackground(0);
      super.drawScreen(mouseX, mouseY, partialTicks);
      this.emailTextField.drawTextBox();
      this.passwordTextField.drawTextBox();
      ScaledResolution sr = new ScaledResolution(this.mc);
      int scaledWidth = sr.getScaledWidth();
      if (sr.getScaledWidth() > 600 && sr.getScaledHeight() > 300) {
         this.fontRendererObj
                 .drawStringWithShadow(
                         "Alt Manager", (float)scaledWidth / 2.0F - (float)this.fontRendererObj.getStringWidth("Alt Manager") / 2.0F, 10.0F, Color.lightGray.getRGB()
                 );
         Gui.drawRect(215, 0, 217, sr.getScaledHeight(), 0x80ffffff);
         Gui.drawRect(217, 28, sr.getScaledWidth(), 30, 0x80ffffff);
      }
      Color loginStatusColor = Color.green;
      if (this.loginStatus.equals("Waiting...")) {
         loginStatusColor = Color.gray;
      }

      if (this.loginThread != null) {
         this.loginStatus = this.loginThread.getStatus();
         loginStatusColor = this.loginThread.getColor();
      }
      Gui.drawRect(3, 8, 207, 34, new Color(15, 15, 15, 100).getRGB());
      this.fontRendererObj
              .drawStringWithShadow(
                      "Current Account: " + mc.session.getUsername(), 5, 12.0F, -1
              );
      this.fontRendererObj
              .drawStringWithShadow(
                      this.loginStatus, 5, 22.0F, loginStatusColor.getRGB()
              );
      if (this.emailTextField.isFocused()) {
         this.passwordTextField.setFocused(false);
      }

      if (this.passwordTextField.isFocused()) {
         this.emailTextField.setFocused(false);
      }

      if (this.emailTextField.getText().isEmpty() && !this.emailTextField.isFocused()) {
         this.fontRendererObj.drawStringWithShadow("E-Mail / E-Mail:Password / Alt-Token", 9, 61.0F, Color.gray.getRGB());
      }

      if (this.passwordTextField.getText().isEmpty() && !this.passwordTextField.isFocused()) {
         this.fontRendererObj.drawStringWithShadow("Password", 9, 91.0F, Color.gray.getRGB());
      }

   }

   @Override
   protected void keyTyped(char typedChar, int keyCode) throws IOException {
      if (keyCode == 28) {
         this.buttonLogin();
      }

      this.emailTextField.textboxKeyTyped(typedChar, keyCode);
      this.passwordTextField.textboxKeyTyped(typedChar, keyCode);
      super.keyTyped(typedChar, keyCode);
   }

   @Override
   protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
      this.emailTextField.mouseClicked(mouseX, mouseY, mouseButton);
      this.passwordTextField.mouseClicked(mouseX, mouseY, mouseButton);
      super.mouseClicked(mouseX, mouseY, mouseButton);
   }

   @Override
   public void updateScreen() {
      this.emailTextField.updateCursorCounter();
      this.passwordTextField.updateCursorCounter();
      super.updateScreen();
   }

   private void lastAlt() {
      List<String> lastAlts = Augustus.getInstance().getLastAlts();
      if (lastAlts.size() > 0) {
         if (lastAlts.size() <= this.clickCounter) {
            this.clickCounter = lastAlts.size() - 1;
         }

         String[] s = lastAlts.get(Math.max(0, this.clickCounter)).split(":");
         this.emailTextField.setText(s[0]);
         this.passwordTextField.setText(s.length > 1 ? s[1] : "");
         --this.clickCounter;
         if (this.clickCounter < 0) {
            this.clickCounter = lastAlts.size() - 1;
         }
      }
   }

   private void clipBoardLogin() {
      String[] s = GuiScreen.getClipboardString().split(":");
      this.username = s[0];
      this.password = s.length > 1 ? s[1] : "";
      this.login();
   }

   private void buttonLogin() {
      if (this.emailTextField.getText().isEmpty() && this.passwordTextField.getText().isEmpty()) {
         StringBuilder randomName = new StringBuilder();
         String alphabet = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ123456789_";
         int random = ThreadLocalRandom.current().nextInt(8, 16);

         for(int i = 0; i < random; ++i) {
            randomName.append(alphabet.charAt(ThreadLocalRandom.current().nextInt(1, alphabet.length())));
         }

         this.username = String.valueOf(randomName);
         this.password = this.passwordTextField.getText();
      } else {
         this.username = this.emailTextField.getText();
         this.password = this.passwordTextField.getText();
      }

      this.login();
   }

   private void login() {
      this.loginThread = new LoginThread(this.username, this.password, false, false);
      this.loginThread.start();
   }

   public static boolean loginToken(String rawInput) {
      if (rawInput == null) {
         return false;
      }
      String text = rawInput.trim();
      if (text.isEmpty()) {
         return false;
      }

      // 1. If user copied the redirected browser URL or tokens from login.live.com
      if (text.contains("login.live.com") || text.contains("access_token=") || text.contains("oauth20_desktop.srf")) {
         try {
            String accessToken = null;
            String refreshToken = null;

            if (text.contains("access_token=")) {
               int start = text.indexOf("access_token=") + "access_token=".length();
               int end = text.indexOf('&', start);
               accessToken = end != -1 ? text.substring(start, end) : text.substring(start);
            }

            if (text.contains("refresh_token=")) {
               int start = text.indexOf("refresh_token=") + "refresh_token=".length();
               int end = text.indexOf('&', start);
               refreshToken = end != -1 ? text.substring(start, end) : text.substring(start);
            }

            if (accessToken != null && !accessToken.isEmpty()) {
               accessToken = accessToken.replaceAll("[\\r\\n\\t ]+", "");
               if (refreshToken != null) {
                  refreshToken = refreshToken.replaceAll("[\\r\\n\\t ]+", "");
               }
               MicrosoftAuthenticator auth = new MicrosoftAuthenticator();
               MicrosoftAuthResult result = auth.loginWithTokens(new AuthTokens(accessToken, refreshToken));
               Minecraft.getMinecraft().session = new Session(
                  result.getProfile().getName(),
                  result.getProfile().getId(),
                  result.getAccessToken(),
                  "microsoft"
               );
               return true;
            }
         } catch (Throwable t) {
            t.printStackTrace();
         }
      }

      // 2. Direct Minecraft Bearer Token (JWT / Minecraft Service token)
      String token = text.replaceAll("[\\r\\n\\t ]+", "");
      if (token.startsWith("Bearer")) {
         token = token.substring(6).trim();
      }
      if (token.startsWith("\"") && token.endsWith("\"")) {
         token = token.substring(1, token.length() - 1);
      }
      if (token.contains("\"accessToken\":\"")) {
         int start = token.indexOf("\"accessToken\":\"") + 15;
         int end = token.indexOf('\"', start);
         if (end != -1) {
            token = token.substring(start, end);
         }
      }

      try {
         URL url = new URL("https://api.minecraftservices.com/minecraft/profile/");
         HttpURLConnection conn = (HttpURLConnection) url.openConnection();
         conn.setRequestProperty("Authorization", "Bearer " + token);
         conn.setRequestProperty("Content-Type", "application/json");
         conn.setRequestMethod("GET");
         conn.setConnectTimeout(6000);
         conn.setReadTimeout(6000);

         int responseCode = conn.getResponseCode();
         if (responseCode != 200) {
            return false;
         }

         BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
         StringBuilder response = new StringBuilder();
         String output;
         while ((output = in.readLine()) != null) {
            response.append(output);
         }
         in.close();

         JSONObject obj = new JSONObject(response.toString());
         String username = obj.getString("name");
         String uuid = obj.getString("id");
         Minecraft.getMinecraft().session = new Session(username, uuid, token, "mojang");
         return true;
      } catch (Throwable t) {
         t.printStackTrace();
         return false;
      }
   }
}