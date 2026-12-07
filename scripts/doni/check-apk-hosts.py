#!/usr/bin/env python3
"""Fails when a built APK still names a host that Doni has cut off (rule R1).

Usage: check-apk-hosts.py HOSTS_FILE APK...

A search in the sources would miss what dependencies bring and what the build
adds; this one reads the APK itself. Every entry is read through zipfile, so
compressed entries are searched too. Each host is looked for regardless of case,
in UTF-8 (dex strings, assets, native libraries, and resources.arsc, found in
UTF-8 on 07/12/2026) and in UTF-16LE (the other encoding a resource string pool
may use). A subdomain of a listed host fails the check as well.

HOSTS_FILE lists full host names, one per line, "#" starting a comment. A parent
domain is not enough: bare "r2.dev" sits in OkHttp's public suffix list
(measured on 07/12/2026), so only the host of the removed service is listed.
"""

import sys
import zipfile

ENCODINGS = ("utf-8", "utf-16-le")


def read_hosts(path):
    with open(path, encoding="utf-8") as lines:
        hosts = (line.split("#", 1)[0].strip().lower() for line in lines)
        return [host for host in hosts if host]


def scan(apk, hosts):
    """Returns the number of entries read and the forbidden hosts found in them."""
    needles = [(host, encoding, host.encode(encoding)) for host in hosts for encoding in ENCODINGS]
    hits = []
    with zipfile.ZipFile(apk) as archive:
        names = archive.namelist()
        # Without dex, the file is no app build and nothing was checked: refuse it
        # rather than report a clean APK.
        if not any(name.endswith(".dex") for name in names):
            raise ValueError("no classes*.dex in it, so it is not an app build")
        for name in names:
            data = archive.read(name).lower()
            hits += [f"{host} ({encoding}) in {name}" for host, encoding, needle in needles if needle in data]
    return len(names), hits


def main(args):
    if len(args) < 2:
        print("usage: check-apk-hosts.py HOSTS_FILE APK...", file=sys.stderr)
        return 2
    hosts_file, apks = args[0], args[1:]
    hosts = read_hosts(hosts_file)
    if not hosts:
        print(f"::error::{hosts_file} lists no host: the check would pass without looking for anything.")
        return 1
    print("Forbidden hosts: " + ", ".join(hosts))
    failed = False
    for apk in apks:
        try:
            entries, hits = scan(apk, hosts)
        except (OSError, zipfile.BadZipFile, ValueError) as error:
            print(f"::error::{apk}: {error}")
            failed = True
            continue
        for hit in hits:
            print(f"::error::{apk}: {hit}")
        failed = failed or bool(hits)
        print(f"{apk}: {entries} entries read, {len(hits)} forbidden host(s) found.")
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
