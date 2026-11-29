# Reference generator for docs/design/pod-cluster-layout.md (Lead Game Designer, 2026-11-29).
# Throwaway design tool, NOT shipped and not part of the mod. Pure Python 3, run: python3 -I pod-cluster-model.py
# It builds the cluster as a voxel dict, flood-fills it (6 neighbours, like mars.dome.SealCheck), prints volumes,
# door-only reachability and the Landing walk legs. The Technical Lead can port the numbers to a JUnit test.
import heapq, math, json, sys
from collections import deque
W,H,YMAX=33,22,8
def octo(n,c):
    reg={(i,j) for j in range(n) for i in range(n) if min(i,n-1-i)+min(j,n-1-j)>=c-1}
    wall={p for p in reg if any((p[0]+dx,p[1]+dy) not in reg for dx,dy in((1,0),(-1,0),(0,1),(0,-1)))}
    return reg,wall,reg-wall
# name: x0,z0,N,c, ceiling profile by depth
pods={
 'SHELTER':(0,1,9,3,[4,5]),
 'OPS':(11,0,11,4,[4,5,6]),
 'UTILITY':(24,12,9,3,[4,4,5]),
 'GREENHOUSE':(0,12,9,3,[4]),
 'AIRLOCK':(12,13,9,3,[4,5]),
 'STORAGE':(24,1,9,3,[4]),
}
vox={}   # (x,y,z)->char
colinfo={} # (x,z)->pod/'tube'
def put(x,y,z,ch): vox[(x,y,z)]=ch
interior={}; walls={}; podof={}
for name,(x0,z0,n,c,prof) in pods.items():
    reg,wall,inn=octo(n,c)
    interior[name]={(x0+i,z0+j) for i,j in inn}
    walls[name]={(x0+i,z0+j) for i,j in wall}
    # depth
    d={}
    dq=deque()
    for p in inn:
        if any((p[0]+dx,p[1]+dy) in wall for dx,dy in((1,0),(-1,0),(0,1),(0,-1))):
            d[p]=1; dq.append(p)
    while dq:
        p=dq.popleft()
        for dx,dy in((1,0),(-1,0),(0,1),(0,-1)):
            q=(p[0]+dx,p[1]+dy)
            if q in inn and q not in d: d[q]=d[p]+1; dq.append(q)
    for p,dd in d.items():
        cy=prof[min(dd,len(prof))-1]
        gx,gz=x0+p[0],z0+p[1]
        colinfo[(gx,gz)]=(name,cy,dd)
    for (gx,gz) in walls[name]: colinfo[(gx,gz)]=(name,4,0)
    for q in list(interior[name]|walls[name]): podof[q]=name
# build columns
for (gx,gz),(name,cy,dd) in colinfo.items():
    put(gx,0,gz,'#')
    if dd==0:
        for y in range(1,4): put(gx,y,gz,'#')
        put(gx,4,gz,'#')
    else:
        for y in range(1,cy): put(gx,y,gz,'.')
        put(gx,cy,gz,'G' if name=='GREENHOUSE' else '#')
# tubes: (axis, fixed, a0,a1)  axis 'x' means runs along x at z=fixed
tubes=[('x',5,9,10),('x',5,22,23),('z',16,11,12),('x',16,9,11),('x',16,21,23),('z',4,10,11)]
tubecells=set()
for ax,f,a0,a1 in tubes:
    for a in range(a0,a1+1):
        for s in(-1,0,1):
            gx,gz=(a,f+s) if ax=='x' else (f+s,a)
            put(gx,0,gz,'#')
            colinfo[(gx,gz)]=('TUBE',4,0 if s else 1)
            if s==0:
                for y in(1,2,3): put(gx,y,gz,'.')
                put(gx,4,gz,'#'); tubecells.add((gx,gz))
            else:
                put(gx,1,gz,'#'); put(gx,2,gz,'='); put(gx,3,gz,'='); put(gx,4,gz,'#')
# doorways: (x,z,kind)
doorways=[(8,5,'D'),(11,5,'o'),(21,5,'o'),(24,5,'D'),(16,10,'o'),(16,13,'D'),(8,16,'D'),(12,16,'o'),(20,16,'o'),(24,16,'D'),(4,9,'D'),(4,12,'o')]
for x,z,k in doorways:
    for y in(1,2): put(x,y,z,'D' if k=='D' else '.')
    put(x,3,z,'#')
# inner chamber (AIRLOCK local origin 12,13)
ax0,az0=12,13
part=[(2,4),(3,4),(4,4),(5,4),(6,4),(2,5),(2,6),(2,7),(6,5),(6,6),(6,7)]
for i,j in part:
    gx,gz=ax0+i,az0+j
    cy=colinfo[(gx,gz)][1]
    for y in range(1,cy): put(gx,y,gz,'#')
    colinfo[(gx,gz)]=('AIRLOCK',cy,-1)
for y in(1,2): put(ax0+4,y,az0+4,'D')
put(ax0+4,3,az0+4,'#')
# outer door
for y in(1,2): put(16,y,21,'D')
put(16,3,21,'#')
# windows
for x in range(14,19): put(x,2,0,'='); put(x,3,0,'=')
for (x,z) in walls['GREENHOUSE']:
    if vox.get((x,2,z))=='#' and (x,z)!=(0,17) and (x,z)!=(8,16): put(x,2,z,'='); put(x,3,z,'=')
# breach, hatch
put(0,2,17,'*'); 
for y in(1,2,3): put(32,y,5,'E')
# fixtures / furniture (global = origin + local)
furn={}
def F(name,items):
    x0,z0=pods[name][:2]
    for ch,i,j in items: furn[(x0+i,z0+j)]=ch
F('SHELTER',[('b',1,2),('b',1,3),('b',1,4),('b',1,5),('b',2,1),('b',2,2),('b',6,1),('b',6,2),('b',7,2),('b',7,3),
  ('T',2,7),('T',3,7),('T',5,7),('T',6,7),('T',7,6)])
F('OPS',[('S',3,1),('J',4,1),('M',5,1),('C',6,1),('C',7,1),('L',2,8)])
F('UTILITY',[('X',2,1),('X',3,1),('X',4,1),('X',5,1),('X',6,1),('W',7,2),('B',7,3),('B',7,4),('B',7,5),('O',2,7),('O',3,7)])
F('STORAGE',[('c',3,1),('c',4,1),('c',5,1),('c',4,7),('c',5,7),('c',6,7)])
F('GREENHOUSE',[('H',6,1)]+[('g',i,6) for i in range(1,8)]+[('g',i,7) for i in range(2,7)])
F('AIRLOCK',[('R',2,1),('R',3,1),('R',5,1),('R',6,1),('K',1,6),('F',7,5),('F',7,6),('d',3,5)])
for (x,z),ch in furn.items():
    assert vox.get((x,1,z))=='.', (x,z,ch,vox.get((x,1,z)))
    put(x,1,z,ch)
for (x,z),ch in furn.items(): pass
# lamps: greedy cover per room (<=2 Manhattan from a lamp cell), lamp = ceiling block
rooms={'SHELTER':interior['SHELTER'],'OPS':interior['OPS'],'UTILITY':interior['UTILITY'],'GREENHOUSE':interior['GREENHOUSE'],'STORAGE':interior['STORAGE']}
air_in=interior['AIRLOCK']
part_g={(ax0+i,az0+j) for i,j in part}
rooms['SUITROOM']={p for p in air_in if p not in part_g and not(ax0+3<=p[0]<=ax0+5 and az0+5<=p[1]<=az0+7)}
rooms['CHAMBER']={(ax0+i,az0+j) for i in(3,4,5) for j in(5,6,7)}
lamps=[]
def cover(cells,name):
    todo=set(cells); out=[]
    cand=sorted(cells)
    while todo:
        best=max(cand,key=lambda p:(len({q for q in todo if abs(q[0]-p[0])+abs(q[1]-p[1])<=2}),-abs(p[0]-sum(q[0] for q in cells)/len(cells))))
        out.append(best)
        todo-={q for q in todo if abs(q[0]-best[0])+abs(q[1]-best[1])<=2}
    return out
for nm,cells in rooms.items():
    for p in cover(cells,nm): lamps.append((nm,p))
# one lamp per tube
for ax,f,a0,a1 in tubes:
    mid=(a0+a1)//2
    p=(mid,f) if ax=='x' else (f,mid)
    lamps.append(('TUBE',p))
lampset={p for _,p in lamps}
# fixtures: ceiling top y per column
def ceil_y(x,z):
    for y in range(YMAX,-1,-1):
        if (x,y,z) in vox and vox[(x,y,z)] in '#G' and y>=4: return y
    return None
for nm,p in lamps:
    cy=colinfo[p][1]
    assert vox[(p[0],cy,p[1])] in '#G',(nm,p)
    vox[(p[0],cy,p[1])]='l'
# roof fixtures on shelter
dish=(4,4); vent=(3,7)
fix={dish:'Q',vent:'V'}
for p,ch in fix.items():
    print('fixture',ch,p,colinfo[p])
    cy=colinfo[p][1]; vox[(p[0],cy+1,p[1])]=ch
# monitor

# (the original run saved the model here for plotting)
# ---- checks
SOLID_CLOSED=set('#=Gl*') # wait * cracked = nonairtight
def airtight(ch,doors_open):
    if ch is None: return False
    if ch=='*': return False
    if ch in '#=GlE': return True
    if ch in 'DA': return not doors_open
    if ch in 'dv': return False
    return ch not in '.' and ch in 'bTMSJCLKHXWBOcRFdg' and False
def passable(ch):  # air-containing (furniture are not airtight blocks except they fill? treat furniture as air for volume)
    return True
def isair(p,doors_open,breached=False):
    ch=vox.get(p)
    if ch is None: return None
    if ch in '#=GlE': return False
    if ch=='*': return True
    if ch in 'DA': return doors_open
    if ch in 'dv': return None
    return True
def flood(start,doors_open,cap=100000,fix_crack=False):
    seen={start}; dq=deque([start]); outside=False
    while dq:
        p=dq.popleft()
        for dx,dy,dz in((1,0,0),(-1,0,0),(0,1,0),(0,-1,0),(0,0,1),(0,0,-1)):
            q=(p[0]+dx,p[1]+dy,p[2]+dz)
            if q in seen: continue
            if q[1]<0: continue
            ch=vox.get(q)
            if ch is None:
                outside=True; continue
            if ch=='*' and fix_crack: continue
            if ch in '#=GlE': continue
            if ch in 'DA' and (not doors_open or q in((16,1,21),(16,2,21))): continue
            if ch in 'QV': outside=True; continue
            seen.add(q); dq.append(q)
    return seen,outside
res={}
# per room with doors closed: seed points
seeds={'SHELTER':(6,1,5),'OPS':(16,1,2),'UTILITY':(28,1,16),'GREENHOUSE':(4,1,16),'AIRLOCK_SUIT':(16,1,15),'CHAMBER':(16,1,19),'STORAGE':(28,1,5)}
tot=0
print('--- doors closed, crack open')
for k,s in seeds.items():
    seen,out=flood(s,False)
    print(k,len(seen),'OUTSIDE' if out else 'sealed')
print('--- doors closed, crack patched')
for k,s in seeds.items():
    seen,out=flood(s,False,fix_crack=True)
    print(k,len(seen),'OUTSIDE' if out else 'sealed')
# hub from monitor
seen,out=flood((16,1,2),False,fix_crack=True); print('hub volume (Ops+open tubes, doors closed):',len(seen),out)
seen,out=flood((16,1,2),True,fix_crack=True); print('all doors open, patched:',len(seen),out)
allv=len(seen)
# air cells y1..? total
print('total air cells counting door cells as air', allv)
# door-only reachability: graph of rooms; cells passable (floor level y1, not furniture)
block=set('bTMSJCLKHXWBOcFRgd')
def walkable(x,z,end=None):
    ch=vox.get((x,1,z))
    if ch is None: return False
    if ch in '.D' or ch in 'gRFdBXO': return ch not in 'bTMSJCLKHXWc' and True
    return False
def dij(src,dst_cells):
    dist={src:0}; pq=[(0,src)]
    best=None
    while pq:
        dd,p=heapq.heappop(pq)
        if dd>dist[p]: continue
        for dx in(-1,0,1):
            for dz in(-1,0,1):
                if dx==0 and dz==0: continue
                q=(p[0]+dx,p[1]+dz)
                if q in dst_cells: pass
                ok = walkable(*q) or q in dst_cells
                if not ok: continue
                if dx and dz and not(walkable(p[0]+dx,p[1]) and walkable(p[0],p[1]+dz)): continue
                nd=dd+(math.sqrt(2) if dx and dz else 1)
                if q not in dist or nd<dist[q]:
                    dist[q]=nd; heapq.heappush(pq,(nd,q))
    return dist
NEW={'spawn':(6,5),'shelter_door':(8,5),'tank':(5,8),'monitor':(16,2),'locker':(13,8),'patch':(1,17),'battery':(30,15),'oven':(26,19),'dustoff':(15,18),'outer':(16,20),'lectern':(15,2),'fieldlocker':(13,19),'bench':(6,13),'hatch':(31,5)}
json.dump({k:list(v) for k,v in NEW.items()},open('/dev/null','w'))
dn=dij(NEW['spawn'],set())
print({k:(round(dn.get(v,-1),1)) for k,v in NEW.items()})
def leg(a,b):
    d=dij(NEW[a],{NEW[b]}); return d.get(NEW[b])
order=['spawn','shelter_door','tank','monitor','locker','patch','battery','dustoff','outer','lectern']
tot=0
for a,b in zip(order,order[1:]):
    l=leg(a,b); tot+=l; print('leg',a,b,round(l,1))
print('landing total',round(tot,1))
for a,b in(('monitor','fieldlocker'),('fieldlocker','outer'),('outer','bench'),('bench','monitor'),('fieldlocker','bench')):
    print('sample leg',a,b,round(leg(a,b),1))
# print lamps
from collections import Counter
print(Counter(n for n,_ in lamps),len(lamps))
print(sorted(lampset))

seen,out=flood((16,1,19),False,fix_crack=True)
for p in sorted(seen):
    for dx,dy,dz in((1,0,0),(-1,0,0),(0,1,0),(0,-1,0),(0,0,1),(0,0,-1)):
        q=(p[0]+dx,p[1]+dy,p[2]+dz)
        if q[1]>=0 and q not in vox: print('leak',p,q)
