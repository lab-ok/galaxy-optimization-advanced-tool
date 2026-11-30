#!/usr/bin/env python3
"""HardcodedKoreanTest의 허용 목록(app/src/test/resources/korean_literal_baseline.txt)을 지금 코드로 다시 만든다.
문구를 리소스로 옮긴 뒤 실행해 허용 개수를 줄인다. 새 문구를 코드에 넣으려고 실행하지 않는다."""
import re, pathlib
ROOT = pathlib.Path(__file__).resolve().parents[2]
# HardcodedKoreanTest(ModuleSources)와 같은 범위: :app·:core·:feature:*의 src/main/java. 경로는 모듈 안 com/labok/goat/… 기준
SRCS = [d for d in [ROOT / 'app/src/main/java', ROOT / 'core/src/main/java'] + sorted(m / 'src/main/java' for m in (ROOT / 'feature').iterdir() if (m / 'src/main').is_dir()) if d.is_dir()]
OUT = ROOT / 'app/src/test/resources/korean_literal_baseline.txt'
# 제외 목록은 테스트의 EXEMPT를 그대로 읽는다(두 곳이 어긋나지 않게)
_TEST = (ROOT / 'app/src/test/java/com/labok/goat/ui/text/HardcodedKoreanTest.kt').read_text()
EXEMPT = re.findall(r'"([^"]+\.kt)"', re.sub(r'//[^\n]*', '', re.search(r'val EXEMPT = listOf\((.*?)\n\s*\)', _TEST, re.S).group(1)))
def count(src):
    code = re.sub(r'/\*.*?\*/', '', src, flags=re.S); code = re.sub(r'//[^\n]*', '', code)
    n = 0
    for line in code.split('\n'):
        if 'LogRepository' in line or re.search(r'\blog\.add\(|\bnote\(|Log\.[diwe]\(', line): continue
        n += sum(1 for m in re.findall(r'"((?:[^"\\]|\\.)*)"', line) if re.search('[가-힣]', m))
    return n
rows = []
for src, f in ((src, f) for src in SRCS for f in src.rglob('*.kt')):
    p = str(f.relative_to(src))
    if any(p.endswith(e) for e in EXEMPT): continue
    n = count(f.read_text())
    if n: rows.append(f'{p} {n}')
rows.sort()
OUT.parent.mkdir(parents=True, exist_ok=True)
OUT.write_text('# 아직 리소스로 옮기지 않은 한국어 문자열(파일 개수). tools/strings/korean_baseline.py로 만든다. 줄기만 해야 한다.\n' + '\n'.join(rows) + '\n')
print(len(rows), 'files', sum(int(r.rsplit(' ',1)[1]) for r in rows), 'literals')
