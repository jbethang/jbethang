package org.thakhin.keyboard;

/** Local composition state. No network, no storage, no editor text logging. */
public final class RomanInput {
    public interface Editor {
        boolean compose(String text);
        boolean commit(String text);
        void finish();
        String before();
        boolean delete(int count);
    }
    private String token="";
    private boolean composing=false;
    public String token(){return token;}
    public boolean isComposing(){return composing;}
    public void clear(){token="";composing=false;}
    public void finish(Editor e){if(composing&&e!=null)e.finish();clear();}
    public void letter(Editor e,String letter,boolean allowed){
        if(!allowed){finish(e);e.commit(letter);return;}
        String next=token+letter;
        if(next.length()>48){finish(e);next=letter;}
        if(composing||token.isEmpty()){
            if(e.compose(next)){token=next;composing=true;return;}
            if(composing)e.finish();composing=false;
        }
        if(e.commit(letter))token=next;
    }
    public boolean replace(Editor e,String word,boolean space){
        if(token.isEmpty())return false;
        String out=word+(space?" ":"");
        if(composing){if(!e.commit(out))return false;e.finish();clear();return true;}
        if(!TypingEngine.romanTail(e.before()).equals(token))return false;
        if(!e.delete(token.length()))return false;
        boolean ok=e.commit(out);if(ok)clear();return ok;
    }
    public boolean deleteComposing(Editor e){
        if(!composing||token.isEmpty())return false;
        String shortened=token.substring(0,token.length()-1);
        if(e.compose(shortened)){token=shortened;if(token.isEmpty()){e.finish();composing=false;}return true;}
        finish(e);return false;
    }
    public void afterDirectDelete(){if(!token.isEmpty())token=token.substring(0,token.length()-1);}
    public void syncSelection(Editor e,int start,int end,int candidatesEnd){
        if(composing&&candidatesEnd>=0&&(start!=candidatesEnd||end!=candidatesEnd))finish(e);
        if(!composing&&!token.isEmpty()&&!TypingEngine.romanTail(e.before()).equals(token))clear();
    }
}
