"""Run from the repository root with Python and ReportLab on Windows."""
from reportlab.pdfgen import canvas
from reportlab.lib.pagesizes import A4
from reportlab.pdfbase import pdfmetrics as fm
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.lib.utils import simpleSplit
from pathlib import Path

for face,suffix in [('UI',''),('Bold','b')]:
    fm.registerFont(TTFont(face,'C:/Windows/Fonts/segoeui'+suffix+'.ttf'))
navy,blue,grey='#101F3C','#2652BF','#435570'
pages=[
('login','Your first sign-in',[
('Install on Windows','Run AstraCode-1.7.0.exe, select a destination and finish the installation. Open AstraCode from Start or the desktop. The Windows build includes Java.'),
('Create one local profile','Choose EN for English. Enter a username of 1–32 characters and type the same password twice. Use at least eight characters. Choose Create account. If you have a backup, restore it here instead.'),
('Return to your studies','On later visits, enter the same username and password. After five failed attempts, wait 30 seconds. Check Caps Lock and the keyboard language. To sign out, select your initial at the top right, then Sign out.')]),
('home','Choose a course',[
('Find your language','Select Java, Python, JavaScript, C++ or C#. Each course has 32 units across eight stages. Open Course path and select one language. Each chapter ends with a project. Use Final challenge at the end to test a function on three inputs.'),
('Decide what to do next','The large panel points to a lesson. It gives priority to an incorrect answer. Choose Continue for your current language. Open Course path for review questions. Correct reviews return after 3, 7 and then 14 days. A miss returns tomorrow.'),
('Adjust your workspace','Use EN or RU to switch languages and the moon or sun to change the theme. The app remembers these preferences after sign-in. All lessons work offline.')]),
('lesson','Follow the code',[
('Read the example','The left menu lists courses and topics. In Theory, read the code beside the explanation. These are prepared teaching examples. Choose Edit code to load an example in the Editor.'),
('Trace each step','Choose From scratch. Select any line in the complete example to see what it does. Predict the output, then select Show values to inspect the changes. With Navi asks you to write the statements in the style of the example.'),
('Keep a useful lesson','Select the star to bookmark the current lesson. Open Home to find it under Bookmarks. Select the star again to remove it. Use Note to write a question about this lesson.')]),
('lab','Change one value',[
('Try the score example','Choose Experiment in Variables. A player starts with three points. Use the plus and minus buttons to adjust the bonus. Watch the number in the second line change.'),
('Predict before checking','Try a bonus of seven. The calculation shows 3 + 7 = 10. Now try a smaller number and explain the change. Reset restores the original example.'),
('Test a boundary','In Conditions, try setting the threshold equal to the price. The strict comparison fails. In Loops, try zero steps and see why the starting value remains unchanged.')]),
('practice','Check your reasoning',[
('Make a prediction','In Variables, practice changes the starting numbers. Read the code again. Click one of three answers and choose Check, or use the number keys 1–3 and press Enter.'),
('Work through a mistake','Choose Ask Navi. Try the question first, then request a hint. Use Step through to inspect the solved example or Drill to fix a typo and rebuild multiline examples.'),
('Continue','Choose Write it myself and go to step 3. Write a full program with the given data. Run only trusted code. The check compares output for that case. Try another input yourself. Drafts last until sign-out.')]),
('project','Build a mini-project',[
('Pick a stage','Select the stage menu in Lessons. Each chapter ends with a guided project. Open Checkout in Numbers and output. Use Experiment to compare the three sets of prices and quantities.'),
('Complete the program','Select Project. Enter the missing operators or names in number order. The code updates as you type. Predict the output without quotes. Select Check. Navi offers a hint. The checker expects the specific fragments used in this example.'),
('Try again','After success, select Copy program to get the full source or Try another input to practice. Progress counts this unit once. Your unfinished fields are cleared when you leave the lesson.')]),
('editor','Write and run code',[
('Start with a trusted program','Open Editor or select Edit code in a lesson. Use only code you trust. It runs with your Windows permissions and can access files and the network. Press Ctrl + Space for suggestions. Use arrows, Tab to insert and Esc to dismiss. Save as keeps your work after sign-out.'),
('Run and inspect','Select Example to try input 40, or enter your own data before running. Select Run or press Ctrl + Enter. Stop ends a long run. Read the console and select the line button near Navi to inspect a reported error. Choose Ask to discuss the code with an optional local model. Verify its advice by running your code.'),
('Check the tools','Each language needs a local tool. Use JDK 25, Python 3, Node.js, g++ or the .NET Framework C# compiler. Restart the app after installing a missing tool. C# needs a class with a static Main method.')]),
('notes','Keep a private notebook',[
('Add a note','Open Notes and choose New note. Select a course and topic. Add a title of up to 100 characters and text of up to 10,000 characters. Save both fields.'),
('Find and change an entry','Search for part of the title, text or language. Clear the search to see everything. Select a row to read its text below the table. Scroll down if needed. Choose Edit to make changes or Open lesson to revisit the topic.'),
('Delete with care','Select a row, choose Delete and confirm. Cancel leaves it in place. Back up first if the entry matters. Restoring a backup replaces the entire database, including other changes.')]),
('progress','Read your progress',[
('Set a daily goal','Select your initial, set the daily goal and choose Save. Today counts first-time solutions. Choose one of nine logos and adjust animations. The window and Navi’s laptop follow your selection. The shortcut uses Navi Terminal.'),
('Understand the numbers','Solved counts distinct exercises across the five courses. Attempts counts checked answers. Accuracy is correct answers divided by attempts. A dash means no attempts yet.'),
('Plan your next session','Each first solve earns 10 XP. Consecutive days with new solutions build a streak. Review with Navi lists recent unresolved mistakes, prioritizing repeated errors. All stages remain accessible.')]),
('profile','Protect your work',[
('Make a backup','Select your initial, then Back up. Choose a writable folder and a new .db file. Keep a separate copy on another device. The note title and body stay encrypted. Other information such as progress is readable.'),
('Restore a trusted copy','Save current work first. Choose Restore, select your own backup and confirm replacement. Sign in with the original credentials. If a file is rejected, check the folder permissions and try another intact copy.'),
('Keep your password','A backup protects against device loss. It cannot recover a forgotten password. There is no password reset. To uninstall, close the app and use Windows Settings → Apps → AstraCode → Uninstall. Your database stays in the .astracode folder under your Windows home directory.')])]
def line(x,y,text,size=11,face='UI',color=navy):
    pdf.setFillColor(color);pdf.setFont(face,size);pdf.drawString(x,y,text)
def heading(i,section,title):
    line(44,790,'Λ   AstraCode',15,'Bold')
    line(391,792,section,10,'Bold',blue)
    pdf.setStrokeColor('#DBE2EF');pdf.line(44,771,551,771)
    line(44,719,title,29,'Bold')
    pdf.line(44,52,551,52);line(44,31,'Java programming     /     Fall 2026',9,'UI',grey);line(513,31,i,9,'Bold',blue)
def block(y,title,txt):
    line(44,y,title,13,'Bold')
    for s in simpleSplit(txt,'UI',11.4,505):
        y-=16
        line(44,y,s,11.4,'UI',grey)
    return y-30
pdf=canvas.Canvas('docs/AstraCode-Guide.pdf',pagesize=A4)
pdf.setTitle('AstraCode | Windows user guide')
for i,(img,title,sections) in enumerate(pages,1):
    heading(f'{i:02} / 10','WINDOWS USER GUIDE',title)
    pdf.drawImage('docs/english-'+img+'.png',44,420,507,275,preserveAspectRatio=True)
    pdf.rect(44,420,507,275,stroke=1,fill=0)
    y=390
    for h,txt in sections:y=block(y,h,txt)
    assert y>30,(title,y)
    pdf.showPage()
pdf.save()
pdf=canvas.Canvas('docs/AstraCode-M1.pdf',pagesize=A4)
pdf.setTitle('AstraCode | Project proposal')
heading('01 / 01','PROJECT PROPOSAL','AstraCode')
y=680
for s in Path('PROPOSAL.md').read_text(encoding='utf-8').splitlines():
    if s.startswith('**'):
        _,h,txt=s.split('**');y=block(y,h,txt.strip())
    if s.startswith('- '):
        h,txt=s[2:].split(' — ');y=block(y,h,txt)
assert y>30,y
pdf.showPage();pdf.save()
