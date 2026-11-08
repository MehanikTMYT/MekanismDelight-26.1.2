#!/usr/bin/env bash
set -euo pipefail
root=$(cd "$(dirname "$0")/.." && pwd)
profile=${1:-base}
cd "$root/qa/server-$profile"
exec java -Dio.netty.transport.noNative=true -Xms256m -Xmx1800m -XX:ActiveProcessorCount=2 -Dmd.qa.root="$root" @libraries/net/neoforged/neoforge/26.1.2.122/unix_args.txt nogui
