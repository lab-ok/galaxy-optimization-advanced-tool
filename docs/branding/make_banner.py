"""README 배너(영·한) 생성: python3 docs/branding/make_banner.py → readme-banner-en/ko.svg·png. 앱 아이콘은 기본 아이콘(톱니 + 염소 옆모습, goat/icon_gear_512.svg — gear_icon.py에서 뽑음)."""
import re
from pathlib import Path
import cairosvg

HERE = Path(__file__).parent
# 기본 앱 아이콘(톱니 + 염소 옆모습). 그라데이션 id가 배너의 bg와 겹치지 않게 바꾼다
LOGO = re.sub(r'^<svg[^>]*>', '', (HERE / 'goat/icon_gear_512.svg').read_text()).rsplit('</svg>', 1)[0].replace('id="bg"', 'id="iconbg"').replace('url(#bg)', 'url(#iconbg)')


def width(text):
    return 44 + sum(21 if '가' <= ch <= '힣' else 7 if ch in ' ·' else 11.5 for ch in text)


def banner(lang, sub, tag, chips):
    x, chip_svg = 430, ''
    for c in chips:
        w = width(c)
        chip_svg += (f'<rect x="{x:.0f}" y="292" width="{w:.0f}" height="44" rx="22" fill="#FFFFFF" fill-opacity="0.08" '
                     f'stroke="#FFFFFF" stroke-opacity="0.18"/><text x="{x + w / 2:.0f}" y="321" text-anchor="middle" '
                     f'font-size="20" fill="#EDE3F2" font-weight="600">{c}</text>')
        x += w + 12
    svg = f'''<svg xmlns="http://www.w3.org/2000/svg" width="1280" height="400" viewBox="0 0 1280 400" font-family="Noto Sans CJK KR">
<defs>
<linearGradient id="bg" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#17131A"/><stop offset="0.55" stop-color="#2A2030"/><stop offset="1" stop-color="#3E2B45"/></linearGradient>
<radialGradient id="glow" cx="0.2" cy="0.5" r="0.5"><stop offset="0" stop-color="#7A5480" stop-opacity="0.55"/><stop offset="1" stop-color="#7A5480" stop-opacity="0"/></radialGradient>
</defs>
<rect width="1280" height="400" rx="32" fill="url(#bg)"/>
<rect width="1280" height="400" rx="32" fill="url(#glow)"/>
<circle cx="1160" cy="60" r="150" fill="#FFFFFF" fill-opacity="0.03"/>
<circle cx="1220" cy="360" r="110" fill="#FFFFFF" fill-opacity="0.025"/>
<svg x="96" y="80" width="240" height="240" viewBox="0 0 512 512">{LOGO}</svg>
<text x="430" y="150" font-size="96" font-weight="800" fill="#FFFFFF" letter-spacing="4">GOAT</text>
<text x="434" y="200" font-size="30" font-weight="600" fill="#D9C7E0">{sub}</text>
<text x="434" y="250" font-size="24" fill="#B9A9C0">{tag}</text>
{chip_svg}
</svg>'''
    (HERE / f'readme-banner-{lang}.svg').write_text(svg)
    cairosvg.svg2png(bytestring=svg.encode(), write_to=str(HERE / f'readme-banner-{lang}.png'), output_width=2560)


banner('en', 'Galaxy Optimization Advanced Tool', 'Samsung Galaxy settings One UI hides — with simple switches.',
       ['No root', 'Free · No ads', 'Fold ready', 'English · 한국어'])
banner('ko', 'Galaxy Optimization Advanced Tool', '갤럭시가 숨겨 둔 설정을 스위치 하나로 바꿉니다.',
       ['루팅 없이', '무료 · 광고 없음', '폴드 지원', '한국어 · English'])
