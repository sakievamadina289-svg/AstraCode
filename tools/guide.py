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
('Install on Windows','Run AstraCode-2.17.0.exe, select a destination and finish the installation. Open AstraCode from Start or the desktop. The Windows build includes Java.'),
('Create one local profile','Choose EN for English. Enter a username of 1–32 characters and type the same password twice. Use at least eight characters. Choose Create profile. If you have a backup, restore it here instead.'),
('Return to your studies','On later visits, enter the same username and password. After five failed attempts, wait 30 seconds. Check Caps Lock and the keyboard language. To sign out, select your initial at the top right, then Sign out.')]),
('home','Choose a course',[
('Plan a session','Choose a language, starting level, plan period and daily minutes. Start lesson opens the selected course. Use Profile to switch courses, change your nickname or add a photo. EN and RU only change the interface.'),
('Daily goal','One correct checked step or review meets the daily goal. Home recommends a lesson and offers a daily challenge. Use Finish when you are done. Select the moon or sun to switch themes.'),
('Optional reminders','From Profile or Finish, choose Gmail. Set a time, enter a Gmail address and a Google app password in the app. Your PC must be on and online for delivery. You can turn reminders off in Profile.')]),
('lesson','Follow the code',[
('Read an example','The Lessons sidebar lists chapters and topics. In Explore, follow the explanation beside the code. Use Trace code to inspect prepared changes in variables. Edit code opens the example in the Editor.'),
('Save a topic','Use the bookmark icon to save a lesson on Home. Select it again to remove the bookmark. Use Note to write a question about the topic.'),
('Find your place','Course path shows your current lesson beside Navi and marks completed topics. Select a node to revisit it. At the end of the basic course try Final challenge on three inputs.')]),
('lab','Change one value',[
('Try the score example','Choose Change in Variables. The player starts with three points. Adjust the bonus with the plus and minus buttons. Watch the second line of code.'),
('Predict before checking','Enter the value after each statement. Explain the change in your own words. Compare your reasoning with the example. Try a different bonus.'),
('Test a boundary','In Conditions, try setting the threshold equal to the price. In Loops, try zero steps and see why the starting value remains unchanged.')]),
('practice','Check your reasoning',[
('Make a prediction','In Predict, select an answer and choose Check. In a guided project, fill the numbered gaps and enter the output. Use the worked example after an attempt.'),
('Work through mistakes','Ask Navi for a hint. Use Drill to repair a typo or order lines. After correcting mistakes, expect another practice example. A missed skill may return for review.'),
('Write code','Choose Write for an example, guided statements or On my own. Run only trusted code. Write the missing statements, test on three inputs and explain new predictions. Compare your thinking with the model or ask the optional local tutor. Save drafts in the Editor before signing out.')]),
('extended-catalogue','Go beyond the basics',[
('Lessons 33–80','Choose Lessons 33–80 on Home or in Lessons. Each of the twelve sections contains four activities. A recommendation brings back missed tasks and schedules reviews.'),
('Practise one skill','Predict return values, assemble statements in order, then repair a bug. Read the provided code for classes and files. File exercises use a temporary directory.'),
('Build a project','Write a function body without the outer declaration. Return an integer for each input. If a check fails, trace the reported input. Explain a fresh case after your code passes.')]),
('editor','Write and run code',[
('Start with a trusted program','Open Editor or select Edit code in a lesson. Use only code you trust. It runs with your Windows permissions and can access files and the network. Press Ctrl + Space for suggestions. Use arrows, Tab to insert and Esc to dismiss. Save as keeps your work after sign-out.'),
('Run and inspect','Select Example to try input 40, or enter your own data before running. Select Run or press Ctrl + Enter. Stop ends a long run. Read the console and select the line button near Navi to inspect a reported error. Choose Ask to discuss the code with an optional local model. Verify its advice by running your code.'),
('Check the tools','Each language needs a local tool. Use JDK 25, Python 3, Node.js, g++ or the .NET Framework C# compiler. Restart the app after installing a missing tool. C# needs a class with a static Main method.')]),
('notes','Keep a private notebook',[
('Add a note','Open Notes and choose New note. Select a course and topic. Add a title of up to 100 characters and text of up to 10,000 characters. Save both fields.'),
('Find and change an entry','Search for part of the title, text or language. Clear the search to see everything. Select a row to read its text below the table. Scroll down if needed. Choose Edit to make changes or Open lesson to revisit the topic.'),
('Delete with care','Select a row, choose Delete and confirm. Cancel leaves it in place. Back up first if the entry matters. Restoring a backup replaces the entire database, including other changes.')]),
('progress','Read your progress',[
('Your weekly report','Open Progress to see completed topics, independent code, recent activity and the practice calendar. The seven-day report compares active days with the previous week. Checked attempts count toward a streak, even when an answer needs work.'),
('Read the milestones','The progress total includes 32 basic lessons and 48 extension activities. Independent coding counts successful basic programs after predictions and self-review. Expand details for attempts, accuracy and XP.'),
('Choose your next task','Follow the weekly recommendation, revisit mistakes or open a new section. The extension suggests another attempt after an error. A first solve counts once.')]),
('profile','Protect your work',[
('Make a backup','Open Profile, then Data and Back up. Choose a writable folder and a new .db file. Keep a separate copy on another device. The note title and body stay encrypted. Other information such as progress is readable.'),
('Restore a trusted copy','Save current work first. Open Profile, then Data and Restore, select your own backup and confirm replacement. Sign in with the original credentials. If a file is rejected, check the folder permissions and try another intact copy.'),
('Keep your password','A backup protects against device loss. It cannot recover a forgotten password. There is no password reset. To uninstall, close the app and use Windows Settings → Apps → AstraCode → Uninstall. Your database stays in the .astracode folder under your Windows home directory.')])]
def line(x,y,text,size=11,face='UI',color=navy):
    pdf.setFillColor(color);pdf.setFont(face,size);pdf.drawString(x,y,text)
def heading(i,section,title):
    line(44,790,'AstraCode   /   2.17',15,'Bold')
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
import sys
if '--guide-only' in sys.argv: sys.exit(0)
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
