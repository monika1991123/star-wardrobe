const window={}
const localStorage={},document={getElementById:()=>({}),querySelector:()=>({})}
const src=require('fs').readFileSync('assets/index.html','utf8').split('<script>')[1].split('</script>')[0]
eval(src+`
for(grade of [2,3])for(let i=0;i<3;i++){
home();start(i);
for(let side of [0,1])if(new Set(deck.map(p=>p[side])).size<18)throw Error(deck)
function tile(){return {classList:{add(){}},className:''}}
for(let k=0;k<18;k++){pick(tile(),k%6);pick(tile(),k%6+6);timer._onTimeout();clearTimeout(timer)}
if(scene!=='result'||pts!==100)throw Error(scene)
wear(0,i+1);load();if(save.dress!==i+1)throw Error()
}
console.log("6 games passed")`)
