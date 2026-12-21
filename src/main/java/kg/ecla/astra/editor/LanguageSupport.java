package kg.ecla.astra.editor;

import java.util.*;
import java.util.regex.*;

/** Local, single-file completion. Offsets use the same UTF-16 coordinates as CodeArea. */
public final class LanguageSupport {
    public record Token(int start,int end,String style){}
    public record Item(String name,String template,String kind){}
    public record Suggestions(int start,int end,List<Item> items){}
    private static final String[] KEYWORDS={
        "abstract assert boolean break byte case catch char class const continue default do double else enum extends final finally float for if implements import instanceof int interface long native new package private protected public record return short static strictfp super switch synchronized this throw throws transient try var void volatile while yield sealed permits",
        "and as assert async await break case class continue def del elif else except finally for from global if import in is lambda match nonlocal not or pass raise return try while with yield",
        "as async await break case catch class const continue debugger default delete do else export extends finally for from function if import in instanceof let new of return static super switch this throw try typeof var void while with yield",
        "alignas auto bool break case catch char class const constexpr continue default delete do double else enum explicit extern float for friend if inline int long namespace new noexcept nullptr operator private protected public return short signed sizeof static struct switch template this throw try typedef typename union unsigned using virtual void volatile while",
        "abstract as async await bool break byte case catch char checked class const continue decimal default delegate do double else enum event explicit extern finally fixed float for foreach get if implicit in int interface internal is long namespace new object operator out override params private protected public readonly ref return sealed set short static string struct switch this throw try typeof uint ulong unchecked unsafe using var virtual void volatile while yield"
    };
    private static final String[] BUILTINS={
        "System String Integer Double Boolean Character Math Scanner Arrays ArrayList List Map HashMap Set HashSet StringBuilder Object Exception Thread",
        "print input len range int float str list dict set tuple bool abs sum min max round sorted enumerate zip map filter reversed type open isinstance super",
        "console Math JSON Array String Number Boolean Object Promise Date Map Set Error require parseInt parseFloat setTimeout setInterval fetch",
        "std cout cin endl string vector array map set queue stack pair size_t getline sort min max swap sqrt abs printf scanf",
        "System Console String Math Convert Array List Dictionary HashSet DateTime Random Exception Int32 Enumerable"
    };
    private static final Pattern NUMBER=Pattern.compile("(?:0[xX][\\da-fA-F_]+|0[bB][01_]+|[0-9][0-9_]*(?:\\.[0-9_]*)?(?:[eE][-+]?[0-9_]+)?)[uUlLfFdDmMnN]*");
    private final int lang;
    private final Set<String> words,known,literals;
    private final Map<String,Item> global=new LinkedHashMap<>();
    private final Map<String,Map<String,Item>> members=new HashMap<>();
    public LanguageSupport(int lang){
        this.lang=lang;
        words=new LinkedHashSet<>(List.of(KEYWORDS[lang].split(" ")));
        known=new LinkedHashSet<>(List.of(BUILTINS[lang].split(" ")));
        literals=lang==1?Set.of("True","False","None"):lang==2?Set.of("true","false","null","undefined","NaN","Infinity"):Set.of("true","false","null");
        configure();
    }
    private boolean identifier(char c){return Character.isUnicodeIdentifierPart(c)||c=='_'||((lang==0||lang==2)&&c=='$');}
    private static int untilLine(String s,int i){
        int end=s.indexOf('\n',i);return end<0?s.length():end;
    }
    private int stringEnd(String s,int i,char q){
        String delim=String.valueOf(q);
        if((lang==1||lang==0||lang==4)&&s.startsWith(delim.repeat(3),i))delim=delim.repeat(3);
        boolean verbatim=lang==4&&i>0&&s.charAt(i-1)=='@';
        i+=delim.length();
        while(i<s.length()){
            char c=s.charAt(i);
            if(!verbatim&&c=='\\'){i=Math.min(s.length(),i+2);continue;}
            if(verbatim&&s.startsWith("\"\"",i)){i+=2;continue;}
            if(s.startsWith(delim,i))return i+delim.length();
            if(c=='\n'&&delim.length()==1&&q!=96&&!verbatim)break;
            i++;
        }
        return -i;
    }
    public List<Token> scan(String s){
        var result=new ArrayList<Token>();
        var number=NUMBER.matcher(s);
        for(int i=0;i<s.length();){
            int start=i;char c=s.charAt(i);String kind;
            if(Character.isWhitespace(c)){i++;continue;}
            if(lang==1?c=='#':s.startsWith("//",i)){
                i=untilLine(s,i);kind="comment";
            }else if(lang!=1&&s.startsWith("/*",i)){
                int end=s.indexOf("*/",i+2);
                i=end<0?s.length():end+2;kind=end<0?"open-comment":"comment";
            }else if(c=='"'||c=='\''||lang==2&&c==96){
                int end=stringEnd(s,i,c);i=Math.abs(end);kind=end<0?"open-string":"string";
            }else if(c=='#'&&(lang==3||lang==4)){
                i++;while(i<s.length()&&Character.isLetter(s.charAt(i)))i++;
                kind="directive";
            }else if(c>='0'&&c<='9'&&number.region(i,s.length()).lookingAt()){
                i=number.end();kind="number";
            }else if(identifier(c)){
                i++;while(i<s.length()&&identifier(s.charAt(i)))i++;
                String name=s.substring(start,i);
                int next=i;while(next<s.length()&&s.charAt(next)==' ')next++;
                kind=words.contains(name)?"keyword":literals.contains(name)?"constant":
                    next<s.length()&&s.charAt(next)=='('?"function":
                    known.contains(name)||Character.isUpperCase(c)?"type":"variable";
            }else{
                i++;kind="{}()[]".indexOf(c)>=0?"bracket":"operator";
            }
            result.add(new Token(start,i,kind));
        }
        return result;
    }
    public boolean inText(String s,int caret,List<Token> tokens){
        for(Token t:tokens){
            if(t.start()>=caret)break;
            if(t.end()<caret)continue;
            if(t.style().startsWith("open-"))return true;
            if(t.style().equals("comment"))return caret<t.end()||!s.startsWith("/*",t.start());
            if(t.style().equals("string"))return caret<t.end();
        }
        return false;
    }
    private void snippet(String name,String template){global.put(name,new Item(name,template,"snippet"));}
    private void methods(String owner,String names){
        var bucket=members.computeIfAbsent(owner,k->new LinkedHashMap<>());
        for(String part:names.split(" ")){
            boolean property=part.startsWith("@");String name=property?part.substring(1):part;
            bucket.put(name,new Item(name,property?name:name+"(|)",property?"field":"method"));
        }
    }
    private void configure(){
        words.forEach(w->global.put(w,new Item(w,w,"keyword")));
        literals.forEach(w->global.put(w,new Item(w,w,"value")));
        for(String name:known){
            boolean call=lang==1||(lang==2&&Character.isLowerCase(name.charAt(0))&&!name.equals("console"));
            global.put(name,new Item(name,call?name+"(|)":name,call?"function":"type"));
        }
        snippet("if",lang==1?"if |:\n    pass":"if (|) {\n    \n}");
        snippet("while",lang==1?"while |:\n    pass":"while (|) {\n    \n}");
        snippet("for",lang==1?"for i in range(|):\n    pass":"for ("+(lang==2?"let":"int")+" i = 0; i < |; i++) {\n    \n}");
        switch(lang){
            case 0 -> {
                snippet("sout","System.out.println(|);");
                snippet("main","public static void main(String[] args) {\n    |\n}");
                methods("System","@out @in @err currentTimeMillis exit");
                methods("System.out","println print printf");methods("System.err","println print");
                methods("String","length charAt contains equals substring split trim strip toUpperCase toLowerCase replace startsWith endsWith indexOf isEmpty valueOf format");
                methods("Scanner","nextLine next nextInt nextDouble hasNext hasNextInt close");
                methods("List","add get set size remove isEmpty contains clear");
                methods("Integer","parseInt valueOf toString");methods("Arrays","toString sort asList copyOf");
            }
            case 1 -> {
                snippet("def","def |():\n    pass");
                methods("String","upper lower strip split join replace startswith endswith find count format isdigit");
                methods("List","append insert pop remove clear sort reverse count index extend copy");
                methods("dict","get items keys values update pop clear");
                methods("math","sqrt floor ceil sin cos pow @pi @e");methods("random","randint choice shuffle random");
            }
            case 2 -> {
                snippet("log","console.log(|);");snippet("function","function |() {\n    \n}");
                methods("console","log warn error info table time timeEnd clear");
                methods("JSON","parse stringify");methods("Array","isArray from of");
                methods("String","@length includes slice substring split trim toUpperCase toLowerCase replace indexOf startsWith endsWith");
                methods("List","@length push pop map filter forEach reduce join slice includes sort find indexOf");
                methods("fs","readFileSync existsSync writeFileSync");
            }
            case 3 -> {
                snippet("cout","std::cout << |;");snippet("cin","std::cin >> |;");
                snippet("main","int main() {\n    |\n    return 0;\n}");
                methods("std","@cout @cin @endl @string @vector @array @map @pair @set sort max min getline swap to_string stoi sqrt abs");
                methods("String","size length empty substr find append clear c_str at");
                methods("List","size empty push_back pop_back front back begin end clear at");
            }
            case 4 -> {
                snippet("cw","Console.WriteLine(|);");snippet("main","static void Main(string[] args) {\n    |\n}");
                methods("Console","WriteLine Write ReadLine Read ReadKey Clear @ForegroundColor");
                methods("System","@Console @Math @String @Collections");
                methods("String","@Length Contains Substring Split Replace ToLower ToUpper Trim StartsWith EndsWith IndexOf IsNullOrEmpty");
                methods("List","@Count Add Remove Contains Clear Sort IndexOf");
                methods("int","Parse TryParse");methods("Convert","ToInt32 ToDouble ToString");
                methods("Math","Abs Max Min Round Floor Ceiling Sqrt Pow @PI");
            }
        }
        if(lang==0||lang==2)methods("Math","abs min max round floor ceil sqrt pow random @PI");
    }
    private String infer(String owner,String prefix){
        if(members.containsKey(owner))return owner;
        if(owner.equals("System.Console")&&lang==4)return "Console";
        String id=Pattern.quote(owner);
        var m=Pattern.compile("(?<![\\w$])"+id+"\\h*=\\h*([^\\r\\n;]+)").matcher(prefix);
        String value="";
        while(m.find())value=m.group(1);
        if(value.startsWith("\"")||value.startsWith("'")||value.startsWith("input(")||value.startsWith("str("))return "String";
        if(value.startsWith("[")||value.startsWith("list(")||value.startsWith("new ArrayList")||value.startsWith("new List"))return "List";
        if(value.startsWith("new Scanner"))return "Scanner";
        if(value.startsWith("{")&&lang==1)return "dict";
        if(Pattern.compile("\\b(?:string|String)\\s+"+id+"\\b").matcher(prefix).find())return "String";
        if(Pattern.compile("\\b(?:List|vector|ArrayList)<[^>\\n]+>\\s+"+id+"\\b").matcher(prefix).find())return "List";
        return owner;
    }
    public Suggestions suggest(String source,int caret,boolean manual){
        int start=caret,end=caret;
        while(start>0&&identifier(source.charAt(start-1)))start--;
        while(end<source.length()&&identifier(source.charAt(end)))end++;
        String typed=source.substring(start,caret);
        var empty=new Suggestions(start,end,List.of());
        int sep=start>=1&&source.charAt(start-1)=='.'?1:lang==3&&start>=2&&source.startsWith("::",start-2)?2:0;
        if(!manual&&typed.isEmpty()&&sep==0)return empty;
        var tokens=scan(source);
        if(inText(source,caret,tokens))return empty;
        var pool=new LinkedHashMap<String,Item>();
        if(sep>0){
            int p=start-sep;
            while(p>0&&(identifier(source.charAt(p-1))||source.charAt(p-1)=='.'))p--;
            String owner=source.substring(p,start-sep);
            if(owner.isEmpty()||owner.length()>128)return empty;
            String type=infer(owner,source.substring(0,p));
            if(!members.containsKey(type))return empty;
            pool.putAll(members.get(type));
        }else{
            for(Token token:tokens){
                if(token.start()==start||token.end()-token.start()>80)continue;
                if(!Set.of("variable","function","type").contains(token.style()))continue;
                String name=source.substring(token.start(),token.end());
                if(!known.contains(name))pool.putIfAbsent(name,new Item(name,token.style().equals("function")?name+"(|)":name,"local"));
            }
            pool.putAll(global);
        }
        String lower=typed.toLowerCase(Locale.ROOT);
        var items=pool.values().stream().filter(item->item.name().toLowerCase(Locale.ROOT).startsWith(lower))
            .filter(item->manual||!item.template().equals(typed))
            .sorted(Comparator.comparingInt((Item item)->item.name().startsWith(typed)?0:1)
                .thenComparingInt(item->item.name().equals(typed)?0:1)
                .thenComparingInt(item->item.kind().equals("local")?0:1))
            .limit(60).toList();
        return new Suggestions(start,end,items);
    }
}
