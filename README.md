# PocketSSH

PocketSSH is an Android Compose mobile SSH client with:

- a quick-connect flow
- a terminal-first workbench
- saved machine cards
- visible security posture and host verification guidance

## Backend

No backend is required for a normal SSH client. The phone can connect directly to the target machine over SSH as long as:

- the machine runs an SSH server
- the phone can reach it over LAN, VPN, or the internet
- authentication and host verification are configured correctly

A backend becomes optional only if you want:

- account sync across devices
- team machine catalogs
- audit logs
- push notifications
- one-time invite links

## Project state

This repository contains a real SSH shell implementation built on JSch:

- password authentication
- private key authentication by pasting PEM/OpenSSH key material
- pinned host fingerprint comparison when provided
- persistent shell channel with live terminal output

The current version is intentionally minimal:

- no SFTP yet
- no local keychain integration yet
- no ANSI terminal emulation yet
- no host catalog persistence yet
