import {ref} from 'vue'
import {defineStore} from 'pinia'
import axios from 'axios'

axios.defaults.withCredentials = true;

export const noteData = defineStore('noteData',()=>{
    const notes = ref([]);
    const currentNote = ref(null);
    const loading = ref(false);

    //查询操作 用get，修改操作与敏感信息 用post
    //成功或失败操作 返回response.data，error操作 返回{}
    
    const getMyNotes = async () => {
        loading.value = true;
        try{
            const path = "/app/getMyNotesQuery"
            const response = await axios.get(path);
            if(response.data.success){
                notes.value = response.data.data;
                //注意这里拿到了后端的笔记数据
            }
            return response.data

        }catch(error){
            console.log("获取笔记失败",error);
            return {
                success : false,
                message : "网络错误"
            }
        }finally{
            loading.value = false;
        }
    }

    const createMyNote = async (title,content) => {
        try{
        const formData = new URLSearchParams();
        formData.append("title",title);
        formData.append("content",content);
        const path = "/app/createMyNote";
        const response = await axios.post(path,formData,{
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            }
        });
        //通过servlet插入笔记
        if(response.data.success){
            await getMyNotes();
            //刷新笔记列表
        }
        return response.data;
        }catch(error){
            console.log("创建笔记失败",error)
            return {
                success : false,
                message : "网络错误"
            }
        }
    }

    const updateMyNote = async (id,title,content) => {
        try{
            const formData = new URLSearchParams();
            formData.append("id",id);
            formData.append("title",title);
            formData.append("content",content);
            const path = "/app/updateMyNote";
            const response = await axios.post(path,formData,{
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded'
                }
            });
            //URLSearchParams()和headers是post专属的传递参数的写法
            if(response.data.success){
                await getMyNotes();
            }
            return response.data;

        }catch(error){
            console.log("更新笔记失败",error);
            return {
                success : false,
                message : "网络错误"
            }
        }
    }

    const deleteMyNote = async (id) => {
        try{
        const formData = new URLSearchParams();
        formData.append("id",id);
        const path = "/app/deleteMyNote";
        const response = await axios.post(path,formData,{
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            }
        });
        if(response.data.success){
            await getMyNotes();
        }
        return response.data;
        }catch(error){
            console.log("删除笔记失败",error);
            return {
                success : false,
                message : "网络错误"
            }
        }
    }

    const importFileToMyNote = async (file,title='')=>{
        //title=''是es6新语法，如果传了值则title为传入的值，如果没有传入，那么title选用默认值''
        try{
            const formData = new FormData();
            formData.append("file",file)
            if(title){
                formData.append("title",title)
            }
            const path = "/app/importFileToMyNote";
            const header = {
                headers:{
                    "Content-Type" : "multipart/form-data"
                }
            }
            
            const response = await axios.post(path,formData,header);
            if(response.data.success){
                await getMyNotes();
            }
            return response.data
            
        }catch(error){
            console.log("导入笔记失败",error);
            return {
                success : false,
                message : "网络错误"
            }
        }
    }

    const setCurrentNote = (note)=>{
            currentNote.value = note?{...note}:null;
            //{... }es6深拷贝写法
    }


    const getMyNoteCount = async()=>{
        try{
            const path = "/app/getMyNoteCount"
            const response = await axios.get(path);
            return response.data

        }catch(error){
            console.log("获取笔记失败",error);
            return {
                success : false,
                message : "网络错误",
            }
        }

    }

    const getUsernameByNote = async(noteId)=>{
        try{
            const path = "/app/getUsernameByNote"
            const response = await axios.get(path,{
                params:{noteId:noteId}
            })
            return response.data
            
        }catch(error){
            console.log("获取用户名失败",error);
            return {
                success : false,
                message : "获取用户名失败",
            }
        }
    }

    return{
        notes,
        currentNote,
        loading,
        getMyNotes,
        createMyNote,
        updateMyNote,
        deleteMyNote,
        importFileToMyNote,
        setCurrentNote,
        getMyNoteCount,
        getUsernameByNote

    }

    
})