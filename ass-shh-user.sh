#!/bin/bash
# Tumia: ./add-ssh-user.sh username password 2026-12-31
useradd -M -s /usr/sbin/nologin -e "$3" "$1" && echo "$1:$2" | chpasswd && echo "Imeundwa: $1 (mwisho $3)"
 