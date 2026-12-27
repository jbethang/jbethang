package org.thakhin.keyboard;
import java.util.Objects;
public final class RomanInputTest {
  private static void eq(Object a,Object b){if(!Objects.equals(a,b))throw new AssertionError(a+" != "+b);}
  private static class Model implements RomanInput.Editor{
    String committed="",composing="";boolean support=true;int reads=0;
    public boolean compose(String t){if(!support)return false;composing=t;return true;}
    public boolean commit(String t){committed+=t;composing="";return true;}
    public void finish(){committed+=composing;composing="";}
    public String before(){reads++;return committed+composing;}
    public boolean delete(int n){if(n>committed.length())return false;committed=committed.substring(0,committed.length()-n);return true;}
  }
  private static void type(RomanInput r,Model e,String s,boolean allowed){for(char c:s.toCharArray())r.letter(e,String.valueOf(c),allowed);}
  public static void main(String[] args){
    RomanInput r=new RomanInput();Model e=new Model();type(r,e,"me",true);eq(r.token(),"me");eq(e.composing,"me");eq(Dictionary.candidates(r.token())[0],"မေတ္တာ");eq(r.replace(e,"mean",true),true);eq(e.committed,"mean ");eq(r.token(),"");
    type(r,e,"metta",true);eq(r.replace(e,TypingEngine.autoSpace(r.token()),true),true);eq(e.committed,"mean မေတ္တာ ");
    type(r,e,"ne",true);eq(r.deleteComposing(e),true);eq(r.token(),"n");r.finish(e);eq(e.committed,"mean မေတ္တာ n");
    Model f=new Model();f.support=false;type(r,f,"cetana",true);eq(f.committed,"cetana");eq(r.replace(f,"စေတနာ",true),true);eq(f.committed,"စေတနာ ");
    Model sensitive=new Model();type(r,sensitive,"me",false);eq(sensitive.committed,"me");eq(r.token(),"");eq(sensitive.reads,0);
    type(r,e,"hi",true);r.syncSelection(e,0,0,2);eq(r.token(),"");eq(r.isComposing(),false);System.out.println("18 actual RomanInput state assertions passed");
  }
}
