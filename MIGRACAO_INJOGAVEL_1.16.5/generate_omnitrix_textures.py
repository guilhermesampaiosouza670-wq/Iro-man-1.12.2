#!/usr/bin/env python3
"""Generate deterministic 64x64 RGBA skin atlases for all 30 Omnitrix forms.
Only Python's standard library is used, so no extra CI package is needed.
"""
import pathlib, struct, sys, zlib

PALETTES = {
    "pyronite": ((218,62,31),(255,159,42),(62,25,30)),
    "tetramand": ((164,48,42),(232,174,105),(66,28,30)),
    "kineceleran": ((37,133,177),(31,222,217),(14,38,66)),
    "petrosapien": ((44,140,188),(158,235,246),(20,53,87)),
    "ectonurite": ((109,65,148),(187,135,218),(28,18,48)),
    "vulpimancer": ((151,81,47),(238,177,91),(44,25,17)),
    "galvanic_mechamorph": ((52,91,93),(100,225,196),(20,39,43)),
    "galvan": ((113,149,65),(199,220,104),(34,49,20)),
    "lepidopterran": ((108,149,70),(211,197,93),(32,53,27)),
    "piscciss_volan": ((39,114,151),(103,208,203),(15,39,58)),
    "vaxasaurian": ((90,137,67),(182,186,96),(32,52,24)),
    "sonorosian": ((108,123,167),(217,224,247),(35,43,75)),
    "polymorph": ((114,186,125),(207,241,154),(36,79,59)),
    "necrofriggian": ((107,180,207),(224,244,251),(27,66,95)),
    "aerophibian": ((54,128,170),(151,213,233),(19,49,77)),
    "crystalsapien": ((91,164,220),(210,241,255),(29,73,130)),
    "florauna": ((71,157,78),(173,229,105),(29,77,43)),
    "nanomech": ((100,138,162),(213,230,241),(35,49,76)),
    "amperi": ((76,146,176),(151,229,239),(29,57,84)),
    "citrakayah": ((38,137,182),(131,229,213),(14,44,75)),
    "ultimate_vaxasaurian": ((70,126,80),(225,192,111),(25,38,30)),
    "ultimate_necrofriggian": ((82,163,192),(233,251,255),(20,47,78)),
    "ultimate_petorosapien": ((65,134,206),(231,249,255),(24,60,108)),
    "ultimate_pyronite": ((191,51,42),(255,208,71),(63,20,23)),
    "ultimate_ectonurite": ((93,47,130),(197,161,229),(26,15,42)),
    "ultimate_sonorosian": ((84,98,154),(228,233,255),(28,36,66)),
    "ultimate_galvanic": ((47,105,103),(120,245,205),(14,42,43)),
    "ultimate_arburian": ((178,68,48),(240,193,110),(48,25,21)),
    "ultimate_kineceleran": ((26,114,173),(161,245,237),(11,35,67)),
    "ultimate_florauna": ((53,136,76),(205,239,111),(21,59,36)),
}

def clamp(v): return max(0, min(255, int(v)))
def blend(a,b,t): return tuple(clamp(a[i]*(1-t)+b[i]*t) for i in range(3))

def png_chunk(kind,data):
    return struct.pack("!I",len(data))+kind+data+struct.pack("!I",zlib.crc32(kind+data)&0xffffffff)

def write_texture(path,palette,seed):
    base,accent,dark=palette
    raw=bytearray()
    for y in range(64):
        raw.append(0)
        for x in range(64):
            zone=(x//8+(y//8)*3+seed)%7
            t=0.14+0.16*((x//8+y//8)%3)
            c=blend(base,accent,t)
            if zone in (1,4): c=blend(c,dark,0.24)
            if x%8 in (0,1) or y%8 in (0,1): c=blend(c,dark,0.30)
            if (x+seed*3)%13 in (0,1) and (y+seed)%9<5: c=blend(c,accent,0.34)
            if 20<=x<=27 and 20<=y<=27:
                dx,dy=x-23.5,y-23.5
                if dx*dx+dy*dy<13: c=blend(accent,(255,255,225),0.22)
            if (x+y+seed)%17==0: c=blend(c,(255,255,255),0.36)
            if y>48: c=blend(c,dark,0.25)
            raw.extend((*c,255))
    png=b"\\x89PNG\\r\\n\\x1a\\n"
    png+=png_chunk(b"IHDR",struct.pack("!2I5B",64,64,8,6,0,0,0))
    png+=png_chunk(b"IDAT",zlib.compress(bytes(raw),9))
    png+=png_chunk(b"IEND",b"")
    path.write_bytes(png)

def main():
    if len(sys.argv)!=2: raise SystemExit("Usage: generate_omnitrix_textures.py <project-dir>")
    root=pathlib.Path(sys.argv[1]).resolve()
    out=root/"src/main/resources/assets/injogavel/textures/entity/omnitrix"
    out.mkdir(parents=True,exist_ok=True)
    for i,(name,palette) in enumerate(PALETTES.items(),1): write_texture(out/(name+".png"),palette,i)
    if len(list(out.glob("*.png")))!=30: raise SystemExit("Expected exactly 30 Omnitrix textures")
    print("Generated 30 Omnitrix 64x64 RGBA textures.")

if __name__=="__main__": main()
