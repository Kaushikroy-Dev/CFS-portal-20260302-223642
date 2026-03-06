#!/bin/bash
tar -xf ./filebeat-6.6.1-linux-x86_64.tar -C /usr/java/
ln -s /usr/java/filebeat-6.6.1-linux-x86_64 /usr/java/filebeat
chown -R root.root /usr/java/filebeat/*


cp ./filebeat.service /etc/systemd/system/filebeat.service
chmod +x /etc/systemd/system/filebeat.service
systemctl enable filebeat.service
systemctl daemon-reload
systemctl start filebeat.service




