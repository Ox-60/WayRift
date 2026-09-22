from pathlib import Path
p=Path('.github/wayrift-scope-fix-20260923.py')
s=p.read_text()
lines=s.splitlines(keepends=True)
found=[i for i,line in enumerate(lines) if line.startswith("config='| `market.hdv-min-reputation`")]
assert len(found)==1,found
lines[found[0]]="config=next(line for line in s.splitlines(keepends=True) if line.startswith('| `market.hdv-min-reputation`'))\n"
s=''.join(lines)
needle='v1.write_text(s)'
assert s.count(needle)==1
addition="""# Remove superseded alignment sentence and future-only enterprise config from the V1 executable scope; snapshots retain all original text.\ns=''.join(line for line in s.splitlines(keepends=True) if not line.startswith('- **Alignement** :') and not any(line.startswith('| `'+key+'`') for key in ('eco.b2c-min-price-ratio','eco.revenue-farmer-ratio','eco.revenue-seller-ratio','eco.revenue-org-ratio')))\n"""
s=s.replace(needle,addition+needle)
p.write_text(s)
print('HOTPATCH_OK: dynamic exact HDV config and future-only flags scoped')
