#!/bin/bash
# Endesha kwenye VPS (Ubuntu) kama root. Inahitaji: VPS + domain yenye NS record kuelekea VPS.
# Mfano: NS record  t.domainyako.com  ->  ns.domainyako.com (A record = IP ya VPS)
set -e
DOMAIN="${1:?Tumia: ./setup-dnstt-server.sh t.domainyako.com}"
apt update && apt install -y golang git iptables
git clone https://www.bamsoftware.com/git/dnstt.git /opt/dnstt || true
cd /opt/dnstt/dnstt-server && go build
./dnstt-server -gen-key -privkey-file /opt/dnstt/server.key -pubkey-file /opt/dnstt/server.pub
echo "PUBLIC KEY (weka kwenye admin panel):"; cat /opt/dnstt/server.pub
# DNSTT inasikiliza 5300; elekeza UDP 53 -> 5300
iptables -t nat -I PREROUTING -p udp --dport 53 -j REDIRECT --to-ports 5300
cat > /etc/systemd/system/dnstt.service <<UNIT
[Unit]
Description=DNSTT server
After=network.target
[Service]
ExecStart=/opt/dnstt/dnstt-server/dnstt-server -udp :5300 -privkey-file /opt/dnstt/server.key $DOMAIN 127.0.0.1:22
Restart=always
[Install]
WantedBy=multi-user.target
UNIT
systemctl daemon-reload && systemctl enable --now dnstt
echo "Imekamilika. Hakikisha UDP 53 iko wazi kwenye firewall ya VPS."
