import {createRouter,createWebHashHistory} from 'vue-router'
import toLogin from '../components/toLogin.vue'
import toRegist from '../components/toRegist.vue'
import home from '../components/Home.vue'
import toNoteList from '../components/ToNoteList.vue'
import toSearchPage from '../components/ToSearchPage.vue'

import {userData} from "../stores/StoreUser"

const router = createRouter({
    history : createWebHashHistory(),
    routes : [
        {
            path:'/toLogin',
            component:toLogin,
            meta:{needLogin:false}
        },
        {
            path:'/toRegist',
            component:toRegist,
            meta:{needLogin:false}
        },
        {
            path:'/',
            component:home,
            meta:{needLogin:true}

        },
        {
            path:'/ToNoteList',
            component:toNoteList,
            meta:{needLogin:true}
        },
        {
            path:'/ToSearchPage',
            component:toSearchPage,
            meta:{needLogin:true}
        }
    ]

})

router.beforeEach((to,from,next)=>{
    const uD = userData();
    const isLoginThis = uD.checkNow();

    if(to.matched.some(record=>record.meta.needLogin)){
        if(!isLoginThis){
            next("/toLogin")
        }else{
            next()
        }
    }
    else{
        if(isLoginThis){
            next("/")
        }else{
            next()
        }
    }
    

})


export default router 
