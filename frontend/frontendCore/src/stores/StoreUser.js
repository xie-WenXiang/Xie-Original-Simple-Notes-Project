//npm install vue-router，pinia，axios
//这个文件储存用户的信息
import {defineStore} from 'pinia'
//pinia页面关闭即丢失(临时状态)
import {ref} from 'vue'
import {useRouter} from 'vue-router'
//注意和useRoute要区分
import axios from 'axios'
//分别导入依赖
axios.defaults.withCredentials = true;


//这里为什么不用export default 用export const?
//答：可扩展性(多个defineStore)，可读性，官方推荐
export const userData = defineStore('userData',() => {
    const user = ref(null)  //储存用户数据
    const isLogin = ref(false)  //登录状态
    const router = useRouter()  //路由实例重定向


    const login = async (username,password) => {

        try{
        const loginServletPath = '/app/login';
        const response = await axios.post(loginServletPath, 
            new URLSearchParams({  // 改为 URLSearchParams
                username: username,
                password: password
            }), {
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            }
        });
        //这里的axios.post类似于表单的作用，不需要表单直接将数据发送请求到服务器中，返回promise
        //await的作用是等待promise请求成功之后，返回响应的结果
        const isSuccess = response.data; //data属性：返回响应回来的JSON数据
        if(isSuccess.success){
            user.value = {username : response.data.data};
            isLogin.value = true;//标记为登录
            localStorage.setItem("isLogin",true);//持久化登录状态(浏览器中)
            localStorage.setItem("username",response.data.data);
            return response.data;
        }
        //这里储存用户的信息是为了记住登录状态
        //和后端的session有着本质区别，session是用来验证用户是否可以登录，以及储存一些敏感信息
        else{
            return response.data;
        }

    }catch(error){
        console.log("login error",error);
        //这里的参数为什么是两个？
        //log是万能打印机，你输入什么打印什么，没有类型和数量限制
        return{
            message : "网络异常",
            success : false
        }
    }

    }



    const regist = async (username,password) => {
        try{
        const registServletPath = '/app/regist';
        const response = await axios.post(registServletPath, 
            new URLSearchParams({  // 改为 URLSearchParams
                username: username,
                password: password
            }), {
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            }
        });
        return response.data
        }catch(error){
            console.log("regist error",error);
            return {
                message : "出现错误",
                success : false
            }

        }
    }


    //注意async别拼错了
    const unlogin = async () => {
        try{
            const unloginServletPath = "/app/unlogin";
            await axios.post(unloginServletPath);

        }catch(error){
            console.log("退出失败",error);
        }finally{
            user.value = null;
            isLogin.value = false;
            localStorage.removeItem("isLogin");
            router.push("/toLogin")//这里是跳转到Loxgin的vue组件页面

        }
    }
    //这里不需要等待，同步即可，所以不需要async
    const checkNow = ()=> {
        const isLoginNow = localStorage.getItem("isLogin") === 'true';
        //注意localStorage只能储存字符串，其他类型储存也会转换为字符串
        //===是严格比较
        isLogin.value = isLoginNow;
        //当页面刷新的时候pinia会清空，导致isLogin=flase状态丢失，需要重新输入状态
        return isLoginNow
        //这里返回的是boolean，不是isLogin对象
    }

    const getUsername = async()=>{
        try{
            const getUsernameServletPath = "/app/getUsername";
            const result = await axios.post(getUsernameServletPath);
            const response = result.data;
            if(response.success){
                return response.data;
            }
            else{
                return response.data
            }
        }catch(error){
            console.log("获取用户名失败",error);
            return{
                message:"出现错误",
                success:false,
            }
        }
    }

    return {
        user,
        isLogin,
        login,
        regist,
        unlogin,
        checkNow,
        getUsername,
    }

})