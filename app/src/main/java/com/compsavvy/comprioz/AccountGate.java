package com.compsavvy.comprioz;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.text.InputType;
import android.util.Patterns;
import android.view.View;
import android.widget.*;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

/** Single local profile, password fallback, optional pattern and device biometrics. */
final class AccountGate {
    private final MainActivity a;
    private final SharedPreferences p;
    private BiometricPrompt prompt;
    private static final int AUTH = BiometricManager.Authenticators.BIOMETRIC_WEAK;
    AccountGate(MainActivity a){this.a=a;p=a.getSharedPreferences("comprioz",0);}
    boolean registered(){return !p.getString("passwordVerifier", "").isEmpty();}
    private EditText field(LinearLayout l,String label,String initial,int type){
        l.addView(a.text(label,13,a.fg(),true));a.gap(l,7);
        EditText e=new EditText(a); e.setSingleLine(true);e.setInputType(type);e.setText(initial);
        e.setTextColor(a.fg());e.setHintTextColor(a.muted());e.setHint(label);
        e.setBackground(a.outline(a.fieldSurface(),12));a.pad(e,14,12);e.setMinHeight(a.dp(50));
        l.addView(e,new LinearLayout.LayoutParams(-1,-2));a.gap(l,13);return e;
    }
    private void revealPassword(LinearLayout l,EditText... fields){
        CheckBox show=new CheckBox(a);show.setText("Show password");show.setTextColor(a.fg());
        show.setOnCheckedChangeListener((v,checked)->{
            for(EditText e:fields){int pos=e.getSelectionEnd();e.setTransformationMethod(checked?android.text.method.HideReturnsTransformationMethod.getInstance():android.text.method.PasswordTransformationMethod.getInstance());if(pos>=0)e.setSelection(Math.min(pos,e.length()));}
        });l.addView(show);a.gap(l,6);
    }
    private LinearLayout page(String heading,String description){
        a.root=a.column();a.root.setBackgroundColor(a.dark?0xff0b1428:a.BG);a.root.setFitsSystemWindows(true);
        a.applySystemBars();
        ScrollView scroll=new ScrollView(a);scroll.setFillViewport(true);LinearLayout page=a.column();a.pad(page,22,20);scroll.addView(page);a.root.addView(scroll,new LinearLayout.LayoutParams(-1,-1));
        LinearLayout brand=a.card(page,a.NAVY);brand.setBackground(a.brandGradient());
        LinearLayout top=a.row();ImageView logo=new ImageView(a);logo.setImageResource(R.drawable.brand_mark);logo.setContentDescription("ComPrioZ app logo");top.addView(logo,new LinearLayout.LayoutParams(a.dp(62),a.dp(62)));
        LinearLayout word=a.column();word.setPadding(a.dp(12),0,0,0);word.addView(a.text("ComPrioZ",28,a.WHITE,true));a.gap(word,5);word.addView(a.text("Speak. Prioritize. Achieve.",13,0xffc8d8ff,false));top.addView(word,new LinearLayout.LayoutParams(0,-2,1));brand.addView(top);
        a.gap(brand,12);brand.addView(a.text("Your private productivity workspace",13,0xffc8d8ff,false));a.gap(page,12);page.addView(a.text(heading,29,a.fg(),true));a.gap(page,8);page.addView(a.text(description,14,a.muted(),false));a.gap(page,16);a.setContentView(a.root);a.root.setAlpha(0f);a.root.animate().alpha(1f).setDuration(190).start();return page;
    }
    private void welcome(String name){
        LinearLayout page=page("Welcome, "+name+"!","Your account is ready. Wishing you a successful and productive journey with ComPrioZ.");
        LinearLayout c=a.card(page,a.surface());TextView mark=a.text("✓",48,a.GREEN,true);mark.setGravity(android.view.Gravity.CENTER);c.addView(mark);a.gap(c,12);
        TextView message=a.text("A fresh start",23,a.fg(),true);message.setGravity(android.view.Gravity.CENTER);c.addView(message);a.gap(c,10);
        TextView wish=a.text("May every priority become progress and every completed task bring you closer to your goals.",16,a.muted(),false);wish.setGravity(android.view.Gravity.CENTER);c.addView(wish);a.gap(c,22);
        a.action(c,"Get started",a.BLUE,a.WHITE,a::unlock);mark.setScaleX(.65f);mark.setScaleY(.65f);mark.animate().scaleX(1f).scaleY(1f).setDuration(430).start();
        page.addView(a.text("Developed by Compsavvy Solutions",12,a.muted(),false));
    }
    void show(){if(registered())lock(false);else register();}
    private void register(){
        LinearLayout page=page("Create your account","Set up your private, on-device profile. No server or email verification is required.");LinearLayout c=a.card(page,a.surface());
        EditText name=field(c,"Full name",a.profile,InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        EditText email=field(c,"Email address","",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText phone=field(c,"Mobile number (optional)","",InputType.TYPE_CLASS_PHONE);
        EditText company=field(c,"Company / organization (optional)","",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        EditText pass=field(c,"Password (8 or more characters)","",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
        EditText confirm=field(c,"Confirm password","",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
        revealPassword(c,pass,confirm);
        CheckBox consent=new CheckBox(a);consent.setText("I understand this is a local profile and there is no online password recovery.");consent.setTextColor(a.fg());c.addView(consent);a.gap(c,12);
        a.action(c,"Create account",a.BLUE,a.WHITE,()->{
            String n=name.getText().toString().trim(), e=email.getText().toString().trim(), ph=phone.getText().toString().trim(), pw=pass.getText().toString();
            if(n.isEmpty()||n.length()>100){name.setError("Enter your full name (max 100 characters)");return;}
            if(e.length()>254||!Patterns.EMAIL_ADDRESS.matcher(e).matches()){email.setError("Enter a valid email address");return;}
            if(!ph.isEmpty()&&(!ph.matches("[+0-9() -]{7,24}")||ph.replaceAll("[^0-9]","").length()<7)){phone.setError("Enter a valid phone number");return;}
            if(!CredentialCodec.validPassword(pw)){pass.setError("Use 8–128 characters");return;}
            if(!pw.equals(confirm.getText().toString())){confirm.setError("Passwords do not match");return;}
            if(!consent.isChecked()){a.toast("Please acknowledge local account recovery limits");return;}
            try{String verifier=CredentialCodec.create(pw);if(!p.edit().putString("profile",n).putString("email",e).putString("phone",ph).putString("company",company.getText().toString().trim()).putString("passwordVerifier",verifier).commit()){a.toast("Could not save account");return;}a.profile=n;welcome(n);}catch(RuntimeException ex){a.toast("Could not create secure credential");}
        });page.addView(a.text("Developed by Compsavvy Solutions · Local profile only",12,a.muted(),false));
    }
    private long remaining(){return Math.max(0,p.getLong("lockedUntil",0)-System.currentTimeMillis());}
    private boolean allowed(){long ms=remaining();if(ms>0){a.toast("Try again in "+((ms+999)/1000)+" seconds");return false;}return true;}
    private boolean check(String key,String value){
        if(!allowed())return false;
        if(CredentialCodec.verify(value,p.getString(key,""))){clearAttempts();return true;}
        int fails=p.getInt("failedAttempts",0)+1;SharedPreferences.Editor edit=p.edit().putInt("failedAttempts",fails);
        if(fails>=5)edit.putInt("failedAttempts",0).putLong("lockedUntil",System.currentTimeMillis()+60000L);edit.commit();
        a.toast(fails>=5?"Too many attempts. Wait 60 seconds.":"Incorrect credential");return false;
    }
    private void clearAttempts(){p.edit().remove("failedAttempts").remove("lockedUntil").apply();}
    void lock(boolean pattern){
        LinearLayout page=page("Sign in",a.profile.isEmpty()?"Welcome back to your workspace.":"Welcome back, "+a.profile+".");LinearLayout c=a.card(page,a.surface());
        if(pattern&&!p.getString("patternVerifier","").isEmpty()){
            c.addView(a.text("Draw your pattern",16,a.fg(),true));PatternView view=new PatternView(a,v->{if(check("patternVerifier",v))a.unlock();});c.addView(view,new LinearLayout.LayoutParams(-1,a.dp(245)));a.action(c,"Use password instead",a.surface(),a.fg(),()->lock(false));
        }else{
            EditText email=field(c,"Email address",p.getString("email",""),InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
            EditText pass=field(c,"Password","",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
            revealPassword(c,pass);
            a.action(c,"Sign in",a.BLUE,a.WHITE,()->{
                if(!email.getText().toString().trim().equalsIgnoreCase(p.getString("email",""))){email.setError("Enter your registered email");return;}
                if(check("passwordVerifier",pass.getText().toString()))a.unlock();
            });
            if(!p.getString("patternVerifier","").isEmpty())a.action(c,"Draw unlock pattern",a.surface(),a.fg(),()->lock(true));
        }
        if(p.getBoolean("biometricEnabled",false))a.action(c,"Face / fingerprint unlock",a.NAVY,a.WHITE,()->{if(allowed())biometric(false);});
        page.addView(a.text("Forgot your password? An enrolled pattern or biometric can unlock the app, but changing security requires the current password. Without a working credential, clearing app data removes the local account and tasks.",12,a.muted(),false));
    }
    private void biometric(boolean enable){
        int status=BiometricManager.from(a).canAuthenticate(AUTH);
        if(status!=BiometricManager.BIOMETRIC_SUCCESS){a.toast("No compatible enrolled biometric. Set up face or fingerprint in Android Settings first.");return;}
        prompt=new BiometricPrompt(a,ContextCompat.getMainExecutor(a),new BiometricPrompt.AuthenticationCallback(){
            @Override public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result){super.onAuthenticationSucceeded(result);clearAttempts();if(enable){if(a.unlocked){p.edit().putBoolean("biometricEnabled",true).apply();a.toast("Biometric unlock enabled");a.render();}}else if(!a.unlocked)a.unlock();}
            @Override public void onAuthenticationError(int code,CharSequence message){super.onAuthenticationError(code,message);a.toast(message.toString());}
            @Override public void onAuthenticationFailed(){super.onAuthenticationFailed();a.toast("Biometric not recognized. Try again or use your password.");}
        });
        prompt.authenticate(new BiometricPrompt.PromptInfo.Builder().setTitle(enable?"Enable biometric unlock":"Unlock ComPrioZ").setSubtitle("Use an enrolled face or fingerprint").setAllowedAuthenticators(AUTH).setNegativeButtonText("Cancel").build());
    }
    private void verifyCurrent(Runnable next){
        if(!allowed())return;LinearLayout c=a.column();c.setBackgroundColor(a.surface());a.pad(c,20,12);EditText input=field(c,"Current password","",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
        AlertDialog d=new AlertDialog.Builder(a).setTitle("Confirm your password").setView(c).setNegativeButton("Cancel",null).setPositiveButton("Continue",null).create();d.setOnShowListener(v->d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(w->{if(check("passwordVerifier",input.getText().toString())){d.dismiss();next.run();}}));d.show();
    }
    private void setupPattern(){
        LinearLayout c=a.column();c.setBackgroundColor(a.surface());a.pad(c,16,10);TextView tip=a.text("Connect at least six different dots.",14,a.fg(),true);c.addView(tip);String[] first={null};AlertDialog[] dialog={null};
        PatternView view=new PatternView(a,value->{if(!CredentialCodec.validPattern(value)){tip.setText("Connect at least six different dots.");return;}if(first[0]==null){first[0]=value;tip.setText("Draw the same pattern again to confirm.");}else if(first[0].equals(value)){try{p.edit().putString("patternVerifier",CredentialCodec.create(value)).apply();}catch(RuntimeException ex){a.toast("Could not save pattern");return;}dialog[0].dismiss();a.toast("Pattern unlock enabled");a.render();}else{first[0]=null;tip.setText("Patterns did not match. Draw a new pattern.");}});c.addView(view,new LinearLayout.LayoutParams(-1,a.dp(250)));dialog[0]=new AlertDialog.Builder(a).setTitle("Set unlock pattern").setView(c).setNegativeButton("Cancel",null).create();dialog[0].show();
    }
    private void changePassword(){
        LinearLayout c=a.column();c.setBackgroundColor(a.surface());a.pad(c,20,12);EditText first=field(c,"New password","",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);EditText second=field(c,"Confirm new password","",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);AlertDialog d=new AlertDialog.Builder(a).setTitle("Change password").setView(c).setNegativeButton("Cancel",null).setPositiveButton("Save",null).create();d.setOnShowListener(v->d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(w->{String value=first.getText().toString();if(!CredentialCodec.validPassword(value)){first.setError("Use 8–128 characters");return;}if(!value.equals(second.getText().toString())){second.setError("Passwords do not match");return;}try{p.edit().putString("passwordVerifier",CredentialCodec.create(value)).apply();}catch(RuntimeException ex){a.toast("Could not update password");return;}d.dismiss();a.toast("Password updated");}));d.show();
    }
    void settings(LinearLayout parent){
        LinearLayout c=a.card(parent,a.surface());c.addView(a.text("Account & security",19,a.fg(),true));a.gap(c,8);c.addView(a.text(p.getString("email","")+"\n"+p.getString("company",""),14,a.muted(),false));a.gap(c,12);
        boolean bio=p.getBoolean("biometricEnabled",false),pattern=!p.getString("patternVerifier","").isEmpty();
        a.action(c,bio?"Disable face / fingerprint":"Enable face / fingerprint",a.BLUE,a.WHITE,()->verifyCurrent(()->{if(bio){p.edit().putBoolean("biometricEnabled",false).apply();a.render();}else biometric(true);}));
        a.action(c,pattern?"Change unlock pattern":"Set unlock pattern",a.surface(),a.fg(),()->verifyCurrent(this::setupPattern));
        if(pattern)a.action(c,"Remove pattern",a.surface(),a.fg(),()->verifyCurrent(()->{p.edit().remove("patternVerifier").apply();a.render();}));
        a.action(c,"Change password",a.surface(),a.fg(),()->verifyCurrent(this::changePassword));
        a.action(c,"Sign out / lock",a.NAVY,a.WHITE,a::lockNow);
        c.addView(a.text("Locks after one minute in the background or on a fresh launch. Biometrics are provided by Android; available methods depend on your device. App data is sandboxed, not separately encrypted.",12,a.muted(),false));
    }
}
