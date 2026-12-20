# Run against a running compose stack; no third-party Python packages.
import json,urllib.request,time,datetime,uuid,subprocess,sys
base='http://localhost:8080/api'
def api(path,data=None):
 r=urllib.request.Request(base+path,data=None if data is None else json.dumps(data).encode(),headers={'Content-Type':'application/json'})
 with urllib.request.urlopen(r) as x:
  b=x.read();return json.loads(b) if b else None
day=datetime.datetime.now(datetime.timezone(datetime.timedelta(hours=3))).date().isoformat()
def stats():return api(f'/stats?from={day}&to={day}')
def wait(expected):
 for _ in range(60):
  if stats()==expected:return
  time.sleep(1)
 raise AssertionError('Projection did not converge')
product='test-'+str(uuid.uuid4());o=api('/purchasing',{'supplier':'test','lines':[{'product':product,'quantity':3,'expiry':day}]})
for a in ['send','confirm','dispatch','arrive','pass','accept','accept']:api('/purchasing/'+o['id'],{'action':a})
assert next(x for x in api('/stock') if x['stock']['id']==product)['available']==3
before=stats();o=api('/orders',{});p='/orders/'+o['id'];o=api(p,{'action':'add','dish':'Бургер','quantity':1});api(p,{'action':'place'});api(p,{'action':'start'});api(p,{'action':'ready','item':o['items'][0]['id']})
if '--failure' in sys.argv:subprocess.run(['docker','compose','stop','clickhouse'],check=True)
try:api(p,{'action':'complete'})
finally:
 if '--failure' in sys.argv:subprocess.run(['docker','compose','start','clickhouse'],check=True);time.sleep(10)
expected={'count':before['count']+1,'totalAmount':before['totalAmount']+250};wait(expected)
e=next(x for x in api('/stats/outbox') if x['order_id']==o['id']);api('/stats/replay/'+e['id'],{});time.sleep(4);wait(expected);print('OK')
