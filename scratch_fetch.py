import re
import json
import urllib.request
import urllib.parse
import os

filepath = r'c:\Users\rudra\AndroidStudioProjects\Itinera\app\src\main\java\com\example\itinera\data\local\OfflinePlacesProvider.kt'
with open(filepath, 'r', encoding='utf-8') as f:
    text = f.read()

pattern = re.compile(r'PlaceEntity\(\s*"([^"]+)",\s*"([^"]+)"')
matches = pattern.findall(text)

def get_wiki_image(title):
    try:
        url = f'https://en.wikipedia.org/w/api.php?action=query&titles={urllib.parse.quote(title)}&prop=pageimages&format=json&pithumbsize=800'
        req = urllib.request.Request(url, headers={'User-Agent': 'Mozilla/5.0'})
        with urllib.request.urlopen(req) as response:
            res = json.loads(response.read().decode())
        pages = res['query']['pages']
        for k, v in pages.items():
            if 'thumbnail' in v:
                return v['thumbnail']['source']
    except Exception as e:
        return None
    return None

results = {}
for pid, title in matches:
    print(f'Fetching: {title}')
    img = get_wiki_image(title)
    if not img:
        img = get_wiki_image(title.replace('Temple', '').strip())
    if not img:
        img = get_wiki_image(title.split(' ')[0])
    if img:
        results[pid] = img
        print(f'Found: {title} -> {img}')
    else:
        print(f'Missing: {title}')

kotlin_code = """package com.example.itinera.data.local

object OfflineImageDatabase {
    val placeImages = mapOf(
"""
for pid, img in results.items():
    kotlin_code += f'        "{pid}" to "{img}",\n'

kotlin_code += """    )
}
"""

outpath = r'c:\Users\rudra\AndroidStudioProjects\Itinera\app\src\main\java\com\example\itinera\data\local\OfflineImageDatabase.kt'
with open(outpath, 'w', encoding='utf-8') as f:
    f.write(kotlin_code.strip())
print('Written to ' + outpath)
