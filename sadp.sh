# SADP helper - add this to ~/.bashrc  (or: source sadp.sh)
# Usage:
#   sadp 2 a          -> read whole Assignment 2, Set A
#   sadp 2 a 3        -> read only Q3 of Assignment 2, Set A
#   sadprun 2 a 3     -> download Q3 code, compile and run it (needs JDK)
SADP_BASE="${SADP_BASE:-https://raw.githubusercontent.com/cpuking/SADP/main}"

_sadp_q() { awk -v q="$1" '/^## Q/{on=($2==("Q" q "."))} on{print} on&&/^---$/{on=0}'; }

sadp() {
  local url="$SADP_BASE/ass$1/set$2.md"
  if [ -n "$3" ]; then curl -fsS "$url" | _sadp_q "$3" | less -R
  else curl -fsS "$url" | less -R; fi
}

sadprun() {
  ( mkdir -p /tmp/sadp && cd /tmp/sadp && rm -f Main.java *.class &&
    curl -fsS "$SADP_BASE/ass$1/set$2.md" | _sadp_q "$3" \
      | awk '/^```java/{f=1;next} /^```/{f=0} f' > Main.java &&
    javac Main.java 2>&1 | grep -v '^Note' ; java Main )
}
