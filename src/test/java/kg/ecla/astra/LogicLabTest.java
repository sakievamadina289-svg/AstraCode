package kg.ecla.astra;

import java.util.*;
import kg.ecla.astra.model.*;
import kg.ecla.astra.runner.LocalRunner;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LogicLabTest {
    @Test void everyTopicHasIndependentCases(){
        for(int id=0;id<Lesson.TOTAL;id++){
            var l=new Lesson(id,false);
            if(l.topic()==0)continue;
            var lab=new LogicLab(l);var en=new LogicLab(new Lesson(id,true));
            assertFalse(lab.question().isBlank());assertFalse(en.reason().isBlank());
            var values=new HashSet<String>();
            for(int i=0;i<5;i++){
                assertEquals(lab.answer(i),en.answer(i));
                assertEquals(lab.header(i),en.header(i));
                assertFalse(lab.answer(i).isBlank());
                assertTrue(lab.accepts(i,lab.answer(i)+"\n"));
                if(i<3)values.add(lab.answer(i));
            }
            assertTrue(values.size()>1,l.title());
            assertFalse(lab.feedback(Collections.nCopies(3,lab.answer(0)).toArray(String[]::new)).isEmpty());
            assertEquals("",lab.technique(sample(l)),l.language()+" "+l.title());
        }
    }
    // Run independent reference solutions in isolated scopes to amortize compiler startup.
    @Test void allLanguageCases(){
        org.junit.jupiter.api.Assumptions.assumeTrue(Boolean.getBoolean("lab.execute"));
        for(int lang=0;lang<5;lang++){
            StringBuilder code=new StringBuilder();
            var expected=new ArrayList<String>();
            for(int pos=0;pos<Lesson.SIZE;pos++){
                var l=new Lesson(Lesson.key(lang,pos),true);
                if(l.topic()==0)continue;
                var lab=new LogicLab(l);
                for(int i=0;i<5;i++){
                    String body=sample(l);
                    if(l.topic()==12){
                        run(lang,lab.program(i,body),List.of(lab.answer(i)));continue;
                    }
                    var block=lab.header(i)+"\n"+body;
                    if(lang==1)code.append("def probe():\n"+block.indent(4)+"probe()\n");
                    else code.append("{\n"+block+"\n}\n");
                    expected.add(lab.answer(i));
                }
            }
            run(lang,Workshop.wrap(new Lesson(Lesson.key(lang,31),true),code.toString()),expected);
        }
    }
    private void run(int lang,String program,List<String> expected){
        var r=new LocalRunner().run(lang,program,"");
        assertEquals(LocalRunner.State.OK,r.state(),r.text());
        var output=r.text().strip().lines().toList();
        assertEquals(expected.size(),output.size(),r.text());
        for(int i=0;i<expected.size();i++)assertEquals(expected.get(i),output.get(i),"lang "+lang+" row "+i);
    }
    private int lang;
    private String by(String... strs){return strs[lang];}
    private String print(String expr){
        return by("System.out.println("+expr+");","print("+expr+")","console.log("+expr+");","std::cout << ("+expr+") << '\\n';","Console.WriteLine("+expr+");");
    }
    private String sample(Lesson l){
        lang=l.course();
        boolean py=lang==1,js=lang==2;
        String num=js?"let ":"int ";
        int topic=l.topic();
        return switch(topic){
            case 1->print(py?"price-1 if price>5 else price":"price>5?price-1:price");
            case 2,9,11,14,15->{
                String init=topic==2?"1":"0",limit=switch(topic){case 2->"rounds";case 9->"days";case 15->"4";default->"3";};
                String cond=topic==14?"data[i]>=5":topic==15?(lang==3?"data[i]<5":"data[i]>=5"):"";
                String add=switch(topic){case 2->"2";case 9->"i+1";case 11->"data[i]";case 15->by("2","data[i]","1","1","3");default->"1";};
                yield (py?"z="+init+"\nfor i in range("+limit+"):\n    "+(cond.isEmpty()?"":"if "+cond+": ")+"z+="+add+"\n":
                    num+"z="+init+"; for("+num+"i=0;i<"+limit+";i++) "+(cond.isEmpty()?"":"if("+cond+")")+" z+="+add+";\n")+print("z");
            }
            case 3->print("word");
            case 4->print("pack*2+1");
            case 5->print("50-qty*price");
            case 6->print("candy%3");
            case 7->print(py?"1 if age>=16 and card==1 else 0":"age>=16 && card==1 ? 1 : 0");
            case 8->print(py?"tickets*(6 if age<12 else 10)":"tickets*(age<12?6:10)");
            case 10->by("int[] b={8,5,9};","b=[8,5,9]\n","let b=[8,5,9];","int b[]={8,5,9};","int[] b={8,5,9};")+print("b[index]");
            case 12->"return n+n"+(py?"":";");
            case 13->print(by("word.length()","len(word)","word.length","word.size()","word.Length"));
            case 16->print(by("name.substring(0,2)","name[:2]","name.slice(0,2)","name.substr(0,2)","name.Substring(0,2)"));
            case 17->print(by("address.indexOf('@')","address.index('@')","address.indexOf('@')","address.find('@')","address.IndexOf('@')"));
            case 18->print(by("Integer.parseInt(text)","int(text)","Number(text)","std::stoi(text)","int.Parse(text)")+"+5");
            case 19->print("\"#\"+"+by("address.split(\"@\")[0]","address.split('@')[0]","address.split('@')[0]","address.substr(0,address.find('@'))","address.Split('@')[0]"));
            case 20->by("var b=new ArrayList<>(List.of(5,2));b.add(x);","b=[5,2]\nb.append(x)\n","let b=[5,2];b.push(x);","std::vector<int> b{5,2};b.push_back(x);","var b=new List<int>{5,2};b.Add(x);")+print(lang==0?"b.get(2)":"b[2]");
            case 21,23->by("Collections.sort(a);","a.sort()\n","a.sort((x,y)=>x-y);","std::sort(a.begin(),a.end());","a.Sort();")+print((topic==23?(lang==0?"a.get(2)-":"a[2]-"):"")+(lang==0?"a.get(0)":"a[0]"));
            case 22->print(by("new HashSet<>(a).size()","len(set(a))","new Set(a).size","std::set<int>(a.begin(),a.end()).size()","a.Distinct().Count()"));
            case 28,29,30,31->{
                String body=by("int z=0; for(int v:a)","z=0\nfor v in a: ","let z=0;for(let v of a)","int z=0;for(int v:a)","int z=0;foreach(int v in a)");
                if(topic==30)yield print(lang==0?"a.get(1)*2":"a[1]*2");
                String expr=topic==28?"v":topic==29?"1":"v*2";
                yield body+(py?"z+="+expr+(topic==28?"":" if v>=5 else 0")+"\n":(topic==28?"":"if(v>=5)")+"z+="+expr+";")+print("z");
            }
            default->switch(lang*4+topic-24){
                case 0->print("Map.of(\"tea\",x).get(\"tea\")");
                case 1->print("Map.of(\"tea\",4).getOrDefault(key,-1)");
                case 2->"var m=new HashMap<>(Map.of(\"tea\",4));m.merge(\"tea\",x,Integer::sum);"+print("m.get(\"tea\")");
                case 3->print("Map.of(\"tea\",4,\"milk\",2).getOrDefault(key,0)*3");
                case 4->"player,pts=pair\nprint(player)";
                case 5->"print({'name':name}['name'])";
                case 6->"print(f'{name}-{len(name)}')";
                case 7->"d={name:score}\nd[name]+=3\nprint(f'{name}-{d[name]}')";
                case 8->"console.log({likes:x}.likes);";
                case 9->"console.log(value??10);";
                case 10->"let double=n=>2*n;console.log(double(x));";
                case 11->"let post={likes:x};console.log('Likes: '+(++post.likes));";
                case 12->"int b=a;b+=2;"+print("a");
                case 13->"int& b=a;b+=2;"+print("a");
                case 14->print("a.at(1)");
                case 15->"int& b=a[0];b+=2;"+print("a[0]+a[1]");
                case 16->print("new {Score=x}.Score");
                case 17->print("value??5");
                case 18->print("new Dictionary<string,int>{{\"Navi\",x}}[\"Navi\"]");
                case 19->"var d=new Dictionary<string,int>{{\"Navi\",x}};"+print("d.ContainsKey(name)?d[name]:-1");
                default->throw new AssertionError();
            };
        };
    }
}
