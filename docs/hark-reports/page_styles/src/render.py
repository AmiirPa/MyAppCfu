import sys, pathlib
from playwright.sync_api import sync_playwright
def render(pairs):
    with sync_playwright() as p:
        b=p.chromium.launch()
        pg=b.new_page(viewport={"width":360,"height":780}, device_scale_factor=3)
        for html, out in pairs:
            pg.goto(pathlib.Path(html).resolve().as_uri()); pg.wait_for_timeout(300)
            pg.evaluate("document.fonts.ready")
            pg.screenshot(path=out)
        b.close()
