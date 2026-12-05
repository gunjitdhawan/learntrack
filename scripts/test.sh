#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
bash scripts/build.sh
if command -v javac >/dev/null 2>&1; then
    compiler=(javac --release 21)
else
    compiler=(java -m jdk.compiler/com.sun.tools.javac.Main -source 21 -target 21)
fi
mkdir -p out/test
"${compiler[@]}" -encoding UTF-8 -Xlint:all -cp out/main -d out/test @<(find src/test/java -name '*.java' | sort)
java -cp out/main:out/test com.airtribe.learntrack.ServiceTests

output=$(java -cp out/main com.airtribe.learntrack.ui.Main <<'INPUT'
wrong
88
2
7
3
999
1
Ada
Lovelace
ada@example.org
Java-1
4
1
Ada
Byron

Java-2
3
1
6
Core Java
A Java course
4
7
9
1
10
1
1
8
1
10
1
1
10
1
1
11
1
12
1
10
1
1
13
2
5
1
10
1
1
11
1
0
INPUT
)
for required in \
    'Choose an option must be a whole number.' \
    'Option not found.' \
    'No students recorded.' \
    'No courses recorded.' \
    'Student #999 was not found.' \
    'Added student #1.' \
    'Ada Byron (batch: Java-2)' \
    'Added course #1.' \
    'Core Java | 4 week(s)' \
    'Course #1 is now inactive.' \
    'Cannot enroll in an inactive course.' \
    'Course #1 is now active.' \
    'already has an active enrollment' \
    'Student #1 deactivated.' \
    'Cannot enroll an inactive student.' \
    'Goodbye!'; do
    if ! grep -Fq "$required" <<< "$output"; then
        printf 'Console output missing: %s\n%s\n' "$required" "$output" >&2
        exit 1
    fi
done
for expected in '1 ACTIVE' '1 COMPLETED' '2 CANCELLED'; do
    read -r id status <<< "$expected"
    grep -Eq "Enrollment #${id} \\| student #1 \\| course #1 \\| [0-9-]+ \\| ${status}$" <<< "$output"
done
output=$(printf '1\nAda\n' | java -cp out/main com.airtribe.learntrack.ui.Main)
grep -Fq 'Goodbye!' <<< "$output"
echo "Console smoke tests passed (full workflow and early EOF)."
