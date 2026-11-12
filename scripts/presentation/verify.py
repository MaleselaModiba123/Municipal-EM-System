import argparse,json,re,pathlib,http.cookiejar,urllib.request,urllib.error,math
parser=argparse.ArgumentParser(description="Verify the prepared local presentation dataset without changing business records.")
parser.add_argument("--credentials-file",required=True)
args=parser.parse_args()
base='http://localhost:8080'
text=pathlib.Path(args.credentials_file).read_text()
staff=re.search(r'Staff password: `([^`]+)`',text).group(1)
resident=re.search(r'Resident password: `([^`]+)`',text).group(1)
def fetch(client,path,method='GET',payload=None,headers=None):
 req=urllib.request.Request(base+path,data=None if payload is None else json.dumps(payload).encode(),method=method,headers={'Accept':'application/json',**({'Content-Type':'application/json'} if payload is not None else {}),**(headers or {})})
 try:response=client.open(req,timeout=20)
 except urllib.error.HTTPError as error:response=error
 raw=response.read().decode();return response.code,json.loads(raw) if raw else None
def token(c):
 code,t=fetch(c,'/auth/csrf');assert code==200;return {t['headerName']:t['token']}
for role,n,password in [('ADMIN',3,staff),('RESIDENT',24,resident)]:
 for i in range(1,n+1):
  uid='990000010'+('1' if role=='ADMIN' else '2')+f'{i:03d}'
  c=urllib.request.build_opener(urllib.request.HTTPCookieProcessor(http.cookiejar.CookieJar()))
  code,u=fetch(c,'/users/login','POST',{'userId':uid,'password':password},token(c));assert code==200 and u['role']==role and 'password' not in u,(uid,code)
  own='/api/municipal/dashboard' if role=='ADMIN' else '/api/resident/dashboard'
  code,d=fetch(c,own);assert code==200,(uid,code)
  code,_=fetch(c,'/api/resident/dashboard' if role=='ADMIN' else '/api/municipal/dashboard');assert code==403
  if role=='ADMIN':
   assert d['residents']==26 and d['totalMeters']==34 and d['assignedMeters']==22 and d['unassignedMeters']==12 and d['pendingRequests']==3 and d['faultyMeters']==2 and d['neverReadMeters']==3 and d['staleMeters']==2 and d['activeAlerts']==5
   assert len(d['areas'])==8 and math.isclose(sum(a['totalKwh'] for a in d['areas']),d['totalKwh'],abs_tol=.001)
   if i==1:
    print('Municipal summary:',json.dumps({k:d[k] for k in ['residents','totalMeters','assignedMeters','unassignedMeters','pendingRequests','faultyMeters','neverReadMeters','staleMeters','activeAlerts','totalKwh']}))
    code,inventory=fetch(c,'/api/municipal/meters?status=INACTIVE&size=100');assert code==200 and inventory['totalElements']==9
    code,requests=fetch(c,'/api/municipal/requests?status=PENDING');assert code==200 and requests['totalElements']==3
  else:
   if i<=19:
    assert d['meter']['status']=='ACTIVE' and len(d['records'])==(85 if i==18 else 81 if i==19 else 90)
    assert math.isclose(sum(r['usageKwh'] for r in d['records']),d['totalKwh'],abs_tol=.001)
    chronological=sorted(d['readings'],key=lambda r:r['recordedAt'])
    assert math.isclose(chronological[-1]['cumulativeKwh']-chronological[0]['cumulativeKwh'],d['totalKwh'],abs_tol=.001)
    if i==1: print('Presentation resident:',u['name'],'total kWh:',round(d['totalKwh'],2),'readings:',len(d['readings']),'alerts:',len(d['alerts']))
   elif i==20: assert d['meter']['status']=='ACTIVE' and not d['readings'] and not d['records']
   else: assert d['meter'] is None and d['meterRequests'][0]['status']==('REJECTED' if i==24 else 'PENDING')
  code,_=fetch(c,'/auth/logout','POST',headers=token(c));assert code==200
print('All 27 presentation account logins, roles, dashboard histories, request states, cross-role protection and logout verified.')
