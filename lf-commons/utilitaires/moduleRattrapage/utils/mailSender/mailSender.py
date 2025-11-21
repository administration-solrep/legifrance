import sys, os
import zipfile
import email, smtplib, ssl
from email import encoders
from email.mime.base import MIMEBase
from email.mime.multipart import MIMEMultipart
from email.mime.text import MIMEText

def fileToString(fileMail):
    with open(fileMail, 'r') as myfile:
        mailBody = myfile.read()
    return mailBody

fileMail=sys.argv[1]
fileAttach=sys.argv[2]
server_smtp_name=sys.argv[3]
server_smtp_port=sys.argv[4]
subject = sys.argv[5]
sender_email = sys.argv[6]
receiver_email = sys.argv[7]
text=fileToString(fileMail)

message = MIMEMultipart()
message["From"] = sender_email
message["To"] = receiver_email
message["Subject"] = subject
message["Bcc"] = receiver_email

message.attach(MIMEText(text, "plain"))

sizeFileMO = round( (os.path.getsize(fileAttach)) / (1024 * 1024), 3)

if sizeFileMO < 10:
  with open(fileAttach, "rb") as attachment:
      part = MIMEBase("text", "shell")
      part.set_payload(attachment.read())

  encoders.encode_base64(part)

  part.add_header(
      "Content-Disposition",
      "attachment; filename= rapportRattrapage"
  )

  message.attach(part)

else:
  with open(fileAttach, "r") as attachment, open("rapportRattrapage","w") as outFile:
      outFile.writelines(line for line in attachment)

  zipObj = zipfile.ZipFile('rapportRattrapage.zip', 'w', zipfile.ZIP_DEFLATED)
  zipObj.write("rapportRattrapage")
  info = zipObj.infolist()[0]
  zipSizeMO = round( info.compress_size / (1024 * 1024), 3)
  zipObj.close()

  if zipSizeMO < 10:
      part = MIMEBase('application', 'zip')
      part.set_payload(open('rapportRattrapage.zip', "rb").read())
      encoders.encode_base64(part)
      part.add_header(
          "Content-Disposition",
          "attachment; filename= rapportRattrapage.zip"
      )
      message.attach(part)

server=smtplib.SMTP(server_smtp_name,server_smtp_port)
server.sendmail(sender_email, receiver_email.split(','), message.as_string())
server.quit()
