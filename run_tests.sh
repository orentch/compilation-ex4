#!/bin/sh
# Runs every input/TEST*.txt through ANALYZER (build it first with `make`).
#
# The comparison is exact, like in the official self-check.py, so an extra
# newline at the end is a failure. ANALYZER runs from an empty directory, to
# catch any dependency on files that only exist on one machine.

root=$(cd "$(dirname "$0")" && pwd)
if [ ! -f "$root/ANALYZER" ]; then
    echo "ANALYZER not found, run make first"
    exit 1
fi

tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
mkdir "$tmp/cwd"
passed=0
failed=0

for f in "$root"/input/TEST*.txt; do
    name=$(basename "$f" .txt)
    out="$tmp/$name.txt"
    exp="$tmp/$name.expected"
    # ignore CRLF line endings added by git on Windows
    tr -d '\r' < "$root/expected_output/${name}_Expected_Output.txt" > "$exp"
    (cd "$tmp/cwd" && java -jar "$root/ANALYZER" "$f" "$out" > /dev/null 2>&1)

    if cmp -s "$exp" "$out"; then
        echo "PASS: $name"
        passed=$((passed + 1))
    else
        failed=$((failed + 1))
        # $(...) drops trailing newlines, so this tells the two cases apart
        if [ -f "$out" ] && [ "$(cat "$exp")" = "$(cat "$out")" ]; then
            echo "FAIL: $name (only the trailing newline differs)"
        else
            echo "FAIL: $name"
            echo "  expected: $(tr '\n' ' ' < "$exp")"
            echo "  got:      $(tr '\n' ' ' < "$out" 2>/dev/null)"
        fi
    fi
done

echo "passed: $passed, failed: $failed"
[ "$failed" -eq 0 ]
