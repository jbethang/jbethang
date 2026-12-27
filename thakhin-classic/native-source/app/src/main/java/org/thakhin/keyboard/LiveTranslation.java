package org.thakhin.keyboard;

import java.text.Normalizer;
import java.util.Locale;

/** Ephemeral source typing + exact, explicitly curated phrase translation. No guessed output. */
final class LiveTranslation {
    static final String[] LANG_CODES={"my","en","ms","zh-CN","zh-TW","th","ar","ja","tl","hi","id","km","ko","bn","pl","pt","ru","es","ta","te","tr","uk","ur","vi"};
    static final String[] LANG_NAMES={"မြန်မာ","English","Bahasa Melayu","简体中文","繁體中文","ไทย","العربية","日本語","Filipino / Tagalog","हिन्दी","Bahasa Indonesia","ខ្មែរ","한국어","বাংলা","Polski","Português","Русский","Español","தமிழ்","తెలుగు","Türkçe","Українська","اردو","Tiếng Việt"};
    static final String[] LANG_ENGLISH={"Myanmar","English","Malay","Chinese (Simplified)","Chinese (Traditional)","Thai","Arabic","Japanese","Filipino / Tagalog","Hindi","Indonesian","Khmer","Korean","Bengali","Polish","Portuguese","Russian","Spanish","Tamil","Telugu","Turkish","Ukrainian","Urdu","Vietnamese"};
    static String menuName(int i){return LANG_NAMES[i].equals(LANG_ENGLISH[i])?LANG_NAMES[i]:LANG_NAMES[i]+" · "+LANG_ENGLISH[i];}
    private static final int[] COMMON={0,1,2,3,4,5,7,8,9,10,11,13,14,16,19,20,22,28};
    // Original common-phrase translations, aligned with ToolPhrases.PAIRS indices above.
    private static final String[][] EXTRA={
      {"Helo","Adakah anda sihat?","Saya baik-baik sahaja.","Terima kasih.","Sama-sama.","Maaf.","Tolong","Ya","Tidak","Gembira bertemu dengan anda.","Jumpa lagi.","Selamat pagi.","Selamat malam.","Di mana?","Tolong bantu saya.","Tidak mengapa.","Sila tunggu.","Selamat hari lahir."},
      {"你好","你好吗？","我很好。","谢谢。","不客气。","对不起。","请","是的","不是","很高兴认识你。","再见。","早上好。","晚安。","在哪里？","请帮帮我。","没关系。","请稍等。","生日快乐。"},
      {"你好","你好嗎？","我很好。","謝謝。","不客氣。","對不起。","請","是的","不是","很高興認識你。","再見。","早安。","晚安。","在哪裡？","請幫幫我。","沒關係。","請稍等。","生日快樂。"},
      {"สวัสดี","สบายดีไหม","สบายดี","ขอบคุณ","ไม่เป็นไร","ขอโทษ","กรุณา","ใช่","ไม่ใช่","ยินดีที่ได้รู้จัก","แล้วพบกันใหม่","อรุณสวัสดิ์","ราตรีสวัสดิ์","อยู่ที่ไหน","กรุณาช่วยฉันด้วย","ไม่เป็นไร","กรุณารอสักครู่","สุขสันต์วันเกิด"},
      {"مرحبا","كيف حالك؟","أنا بخير.","شكرًا.","عفوًا.","آسف.","من فضلك","نعم","لا","سعيد بلقائك.","إلى اللقاء.","صباح الخير.","تصبح على خير.","أين هو؟","من فضلك ساعدني.","لا بأس.","انتظر من فضلك.","عيد ميلاد سعيد."},
      {"こんにちは","お元気ですか？","元気です。","ありがとうございます。","どういたしまして。","ごめんなさい。","お願いします","はい","いいえ","はじめまして。","また会いましょう。","おはようございます。","おやすみなさい。","どこですか？","助けてください。","大丈夫です。","少々お待ちください。","お誕生日おめでとうございます。"},
      {"Kumusta","Kumusta ka?","Mabuti naman ako.","Salamat.","Walang anuman.","Paumanhin.","Pakiusap","Oo","Hindi","Ikinagagalak kitang makilala.","Magkita tayong muli.","Magandang umaga.","Magandang gabi.","Nasaan ito?","Tulungan mo ako, pakiusap.","Ayos lang.","Sandali lang, pakiusap.","Maligayang kaarawan."},
      {"नमस्ते","आप कैसे हैं?","मैं ठीक हूँ।","धन्यवाद।","आपका स्वागत है।","माफ़ कीजिए।","कृपया","हाँ","नहीं","आपसे मिलकर खुशी हुई।","फिर मिलेंगे।","सुप्रभात।","शुभ रात्रि।","यह कहाँ है?","कृपया मेरी मदद करें।","कोई बात नहीं।","कृपया प्रतीक्षा करें।","जन्मदिन मुबारक हो।"},
      {"Halo","Apa kabar?","Saya baik-baik saja.","Terima kasih.","Sama-sama.","Maaf.","Tolong","Ya","Tidak","Senang bertemu dengan Anda.","Sampai jumpa.","Selamat pagi.","Selamat malam.","Di mana?","Tolong bantu saya.","Tidak apa-apa.","Mohon tunggu.","Selamat ulang tahun."},
      {"សួស្តី","តើអ្នកសុខសប្បាយទេ?","ខ្ញុំសុខសប្បាយ។","អរគុណ។","មិនអីទេ។","សុំទោស។","សូម","បាទ/ចាស","ទេ","រីករាយដែលបានស្គាល់អ្នក។","ជួបគ្នាម្តងទៀត។","អរុណសួស្តី។","រាត្រីសួស្តី។","នៅឯណា?","សូមជួយខ្ញុំផង។","មិនអីទេ។","សូមរង់ចាំបន្តិច។","រីករាយថ្ងៃកំណើត។"},
      {"안녕하세요","잘 지내세요?","저는 잘 지내요.","감사합니다.","천만에요.","죄송합니다.","부탁합니다","네","아니요","만나서 반갑습니다.","또 만나요.","좋은 아침입니다.","안녕히 주무세요.","어디에 있어요?","도와주세요.","괜찮아요.","잠시 기다려 주세요.","생일 축하합니다."},
      {"নমস্কার","আপনি কেমন আছেন?","আমি ভালো আছি।","ধন্যবাদ।","স্বাগতম।","দুঃখিত।","অনুগ্রহ করে","হ্যাঁ","না",null,null,null,null,null,null,null,null,null},
      {"Cześć","Jak się masz?","Mam się dobrze.","Dziękuję.","Proszę bardzo.","Przepraszam.","Proszę","Tak","Nie",null,null,null,null,null,null,null,null,null},
      {"Olá","Como você está?","Estou bem.","Obrigado.","De nada.","Desculpe.","Por favor","Sim","Não",null,null,null,null,null,null,null,null,null},
      {"Здравствуйте","Как дела?","У меня всё хорошо.","Спасибо.","Пожалуйста.","Извините.","Пожалуйста","Да","Нет",null,null,null,null,null,null,null,null,null},
      {"Hola","¿Cómo estás?","Estoy bien.","Gracias.","De nada.","Lo siento.","Por favor","Sí","No",null,null,null,null,null,null,null,null,null},
      {"வணக்கம்","நீங்கள் எப்படி இருக்கிறீர்கள்?","நான் நன்றாக இருக்கிறேன்.","நன்றி.","பரவாயில்லை.","மன்னிக்கவும்.","தயவுசெய்து","ஆம்","இல்லை",null,null,null,null,null,null,null,null,null},
      {"నమస్కారం","మీరు ఎలా ఉన్నారు?","నేను బాగున్నాను.","ధన్యవాదాలు.","పర్వాలేదు.","క్షమించండి.","దయచేసి","అవును","కాదు",null,null,null,null,null,null,null,null,null},
      {"Merhaba","Nasılsınız?","İyiyim.","Teşekkür ederim.","Rica ederim.","Özür dilerim.","Lütfen","Evet","Hayır",null,null,null,null,null,null,null,null,null},
      {"Привіт","Як справи?","У мене все добре.","Дякую.","Будь ласка.","Вибачте.","Будь ласка","Так","Ні",null,null,null,null,null,null,null,null,null},
      {"السلام علیکم","آپ کیسے ہیں؟","میں ٹھیک ہوں۔","شکریہ۔","کوئی بات نہیں۔","معاف کیجیے۔","براہ کرم","جی ہاں","نہیں",null,null,null,null,null,null,null,null,null},
      {"Xin chào","Bạn khỏe không?","Tôi khỏe.","Cảm ơn.","Không có gì.","Xin lỗi.","Làm ơn","Có","Không",null,null,null,null,null,null,null,null,null}
    };
    static final int MAX_SOURCE=320, MAX_REQUESTS=12, MAX_CLOUD_CHARS=2400;
    private String source="",preview="",status="";
    private int target=1;
    private boolean pendingE=false,cloud=false,closed=false;
    private long revision=0;
    private int requestCount=0,cloudChars=0;
    synchronized String source(){return source;}
    synchronized String sourceDisplay(){return source+(pendingE?"◌ေ":"");}
    synchronized String preview(){return preview;}
    synchronized String status(){return status;}
    synchronized int target(){return target;}
    synchronized boolean isCloud(){return cloud;}
    synchronized long revision(){return revision;}
    synchronized boolean add(String key,boolean myanmar,boolean held){
        if(closed)return false;
        String next;boolean newPending=false;
        if(myanmar){TypingEngine.Edit e=TypingEngine.myanmar(source,key,pendingE,held);next=source.substring(0,Math.max(0,source.length()-e.remove))+e.insert;newPending=e.pending;}
        else next=source+key;
        if(next.length()>MAX_SOURCE)return false;
        source=next;pendingE=newPending;changed();return true;
    }
    synchronized void delete(){if(closed)return;if(pendingE)pendingE=false;else if(!source.isEmpty())source=source.substring(0,source.offsetByCodePoints(source.length(),-1));changed();}
    synchronized void clear(){source="";pendingE=false;changed();}
    synchronized void setTarget(int value){if(closed||value<0||value>=LANG_CODES.length)return;target=value;changed();}
    synchronized void setCloud(boolean on){if(closed)return;cloud=on;changed();}
    synchronized void close(){closed=true;cloud=false;source="";preview="";status="";pendingE=false;revision++;}
    synchronized boolean current(long expected){return !closed&&revision==expected;}
    synchronized boolean maySend(long expected){return current(expected)&&cloud&&!source.trim().isEmpty()&&!pendingE&&preview.isEmpty()&&requestCount<MAX_REQUESTS&&cloudChars+source.length()<=MAX_CLOUD_CHARS;}
    synchronized boolean reserve(long expected){if(!maySend(expected))return false;requestCount++;cloudChars+=source.length();return true;}
    synchronized void cloudPending(long expected){if(current(expected)&&cloud&&preview.isEmpty())status="Google translation…";}
    synchronized void cloudResult(long expected,String result,String error){if(!current(expected)||!cloud)return;preview=result==null?"":result;status=preview.isEmpty()?(error==null?"Google translation unavailable":error):"Google Cloud · preview";}
    synchronized String take(){if(closed||preview.isEmpty()||pendingE)return "";String out=preview;close();return out;}
    private void changed(){revision++;preview=pendingE?"":lookup(source,target);if(preview==null)preview="";status=source.trim().isEmpty()?"Type a phrase":pendingE?"Continue typing":!preview.isEmpty()?"Offline phrase · preview":cloud?"Waiting for Google translation…":"No exact offline phrase";}
    static String normalize(String s,int lang){
        String n=Normalizer.normalize(s==null?"":s.trim(),Normalizer.Form.NFC).toLowerCase(Locale.ROOT)
                .replaceAll("[\\s။၊.!?。！？؟।]+$","").replaceAll("\\s+"," ");
        if(lang==0||lang==3||lang==4||lang==5||lang==7||lang==11)n=n.replace(" ","");
        return n;
    }
    static String lookup(String source,int target){
        if(source==null||source.trim().isEmpty()||target<0||target>=LANG_CODES.length)return null;
        // Myanmar/English: preserve every existing 40-pair entry.
        String found=null;
        for(int i=0;i<ToolPhrases.PAIRS.length;i++){
            String[] row=ToolPhrases.PAIRS[i];
            boolean match=normalize(source,0).equals(normalize(row[0],0))||normalize(source,1).equals(normalize(row[1],1));
            int common=-1;for(int k=0;k<COMMON.length;k++)if(COMMON[k]==i){common=k;break;}
            if(common>=0)for(int l=0;l<EXTRA.length&&!match;l++){String other=EXTRA[l][common];if(other!=null)match=normalize(source,l+2).equals(normalize(other,l+2));}
            if(match){String candidate=target<2?row[target]:common>=0?EXTRA[target-2][common]:null;if(candidate!=null){if(found!=null&&!found.equals(candidate))return null;found=candidate;}}
        }
        // Friendly abbreviated greeting: exact alias only.
        if(found!=null)return found;
        if(normalize(source,1).equals("hi"))return lookup("Hello",target);
        return null;
    }
}
