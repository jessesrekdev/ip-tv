const channels=JSON.parse(TV.catalogue());
const categories=[...new Set(channels.map(c=>c.cat))].sort();
const tabs=['Home','Channels','Search','Favorites'];
const main=document.querySelector('main'), nav=document.querySelector('nav');
const stack=[];
let page='Home', category='All', query='', current, failed=false;
const get=(k,d)=>JSON.parse(localStorage.getItem(k)||JSON.stringify(d));
const put=(k,v)=>localStorage.setItem(k,JSON.stringify(v));
const saved=new Set(get('favorites',[]));
const title=s=>s.charAt(0).toUpperCase()+s.slice(1);
function add(parent,tag,text='',cls=''){
    const node=document.createElement(tag);
    node.className=cls; node.textContent=text; parent.appendChild(node);
    return node;
}
function button(parent,text,action,cls=''){
    const b=add(parent,'button',text,cls); b.onclick=action; return b;
}
function visit(next){
    if(page!==next){stack.push(page);page=next;}
    render();
}
function goBack(){
    if(page==='Player') TV.closePlayer();
    if(!stack.length && page==='Home') return TV.exit();
    page=stack.pop()||'Home';render();
}
function watch(c){
    current=c; failed=false;
    if(page==='Search' && query.trim()) put('recent',[query,...get('recent',[]).filter(s=>s!==query)].slice(0,6));
    visit('Player');
    TV.play(channels.indexOf(c),get('auto',true),get('keep',true));
}
function card(parent,c,cls='row'){
    const b=button(parent,'',()=>watch(c),cls);
    const img=add(b,'img','','logo');
    img.alt=''; img.loading='lazy'; img.onerror=()=>img.hidden=true;
    if(/^https?:/.test(c.logo)) img.src=c.logo; else img.hidden=true;
    const label=add(b,'span',c.name,'name');
    add(label,'small',[c.country,c.quality].filter(Boolean).join(' · '),'muted');
}
function categoryButtons(parent){
    const grid=add(parent,'div','','grid');
    categories.forEach(c=>button(grid,title(c),()=>{category=c;visit('Category');}));
}
function home(){
    const c=channels.find(c=>c.name==='NTV Uganda')||channels[0];
    const hero=add(main,'section','','hero');
    add(hero,'h1',c.name);button(hero,'▶  Watch live',()=>watch(c),'primary');
    add(main,'h2','Uganda channels');
    const strip=add(main,'div','','strip');
    channels.filter(c=>c.cat==='uganda').forEach(c=>card(strip,c,'tile'));
    add(main,'h2','Browse by category'); categoryButtons(main);
}
function directory(){
    add(main,'h1',page==='Category'?title(category):'Channels');
    if(page==='Channels'){
        const strip=add(main,'div','','strip filters');
        ['All',...categories].forEach(c=>button(strip,title(c),()=>{category=c;render();},category===c?'selected':''));
        const selected=strip.querySelector('.selected');
        if(selected) strip.scrollLeft=selected.offsetLeft-strip.offsetLeft;
    }
    const grid=add(main,'div','',page==='Channels'?'grid':'');
    channels.filter(c=>category==='All'||c.cat===category).forEach(c=>card(grid,c,page==='Channels'?'tile':'row'));
}
function search(){
    add(main,'h1','Search');
    const input=add(main,'input');input.type='search';input.placeholder='Search channels';input.value=query;
    const results=add(main,'div');
    function update(){
        query=input.value;results.replaceChildren();
        if(!query.trim()){
            const recent=get('recent',[]);
            if(recent.length) add(results,'h2','Recent searches');
            recent.forEach(s=>{
                const row=add(results,'div','','pair');
                button(row,s,()=>{input.value=s;update();});
                button(row,'×',()=>{put('recent',recent.filter(v=>v!==s));update();}).ariaLabel='Remove '+s;
            });
            add(results,'h2','Categories'); categoryButtons(results);return;
        }
        const matches=channels.filter(c=>c.name.toLowerCase().includes(query.trim().toLowerCase()));
        add(results,'h2',matches.length?'Results ('+matches.length+')':'No channels found');
        matches.forEach(c=>card(results,c));
    }
    input.oninput=update;update();
}
function toggle(c){
    if(saved.has(c.id)) saved.delete(c.id); else saved.add(c.id);
    put('favorites',[...saved]);render();
}
function favorites(){
    add(main,'h1','Favorites');
    if(!saved.size){
        add(main,'p','Star a channel while watching to save it here.');
        button(main,'Browse channels',()=>{category='All';visit('Channels');},'primary');
    }
    channels.filter(c=>saved.has(c.id)).forEach(c=>{
        const row=add(main,'div','','pair');card(row,c);
        button(row,'★',()=>toggle(c),'active').ariaLabel='Remove '+c.name;
    });
}
function player(){
    if(failed){
        add(main,'h2','Stream unavailable');
        button(main,'Retry',()=>watch(current),'primary');
        button(main,'Choose another channel',goBack);
    }
    add(main,'h1',current.name);
    add(main,'p',[current.country,title(current.cat),current.quality].filter(Boolean).join(' · '));
    button(main,saved.has(current.id)?'★  Saved':'☆  Favorite',()=>toggle(current));
    button(main,'⛶  Fullscreen',()=>TV.fullscreen());
    if(current.desc) add(main,'p',current.desc);
    add(main,'h2','More channels');
    channels.filter(c=>c.cat===current.cat && c!==current).forEach(c=>card(main,c));
}
function showError(){failed=true;if(page==='Player')render();}
function settings(){
    add(main,'h1','Settings');add(main,'h2','Playback');
    for(const [key,label] of [['auto','Auto-play on open'],['keep','Keep screen on during playback']]){
        const row=add(main,'label',label,'setting'), input=add(row,'input');
        input.type='checkbox';input.checked=get(key,true);input.onchange=()=>put(key,input.checked);
    }
    add(main,'h2','About');add(main,'p','Muno X TV · Version 1.0');
}
function render(){
    main.replaceChildren();nav.replaceChildren();
    document.querySelector('header').hidden=page==='Player';
    document.querySelector('#settings').hidden=page==='Settings';
    nav.hidden=page==='Player'||page==='Settings';
    if(!tabs.includes(page)) button(main,'‹  Back',goBack);
    const views={Home:home,Channels:directory,Category:directory,Search:search,Favorites:favorites,Player:player,Settings:settings};
    views[page]();
    tabs.forEach((name,i)=>{
        const b=button(nav,'',()=>{if(name==='Channels')category='All';visit(name);},(page===name||(page==='Category'&&name==='Channels'))?'active':'');
        add(b,'b',['⌂','▣','⌕','☆'][i]);add(b,'span',name);
    });
    window.scrollTo(0,0);
}
document.querySelector('#settings').onclick=()=>visit('Settings');
render();setTimeout(()=>document.querySelector('#splash').hidden=true,650);
