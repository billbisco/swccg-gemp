from fly import *
sc=scene('arrival'); sc={**sc,'beats':[{'flight':'arrival'},{'text':'x'}]}
with sync_playwright() as pw:
    b,pg=open_page(pw,1600,900,sc); pg.wait_for_selector('.ss-flight-on'); L=pg.evaluate('run.pause(0)'); pg.evaluate(f'run.pause({L})')
    pg.add_style_tag(content='.ss-top,.ss-subtitle,.ss-overlay::after{display:none!important}'); pg.wait_for_timeout(600)
    im=cv2.imdecode(np.frombuffer(pg.screenshot(),np.uint8),1); b.close()
cv2.imwrite(W+'/images/sabacc/prologue/lucky-break.jpg',im,[cv2.IMWRITE_JPEG_QUALITY,80,cv2.IMWRITE_JPEG_PROGRESSIVE,1])
