import {defineStore} from 'pinia'
import {ref,reactive,computed} from 'vue'
import axios from 'axios'

export const SearchNoteData = defineStore("SearchNoteData",()=>{

    const searchHistory = ref([]);
    const typeHistory = ref([]);

    const searchByTitle = async(currentKeyword = null)=>{
        if(!currentKeyword ||!currentKeyword.trim()){
            return {
                success:false,
                message:"请先输入关键词"
            }
        }

        try{
            const path = "/app/searchMyNoteTitle";
            const resultA = await axios.get(path,
                {params:{keyword:currentKeyword}}
            );

            const response = resultA.data;
            if(response.success){
                addKeywordToLocalStorage(currentKeyword,"title");
            }
            return response;

        }catch(error){
            console.log("获取笔记失败",error);
            return {
                message:"查找笔记失败",
                success:false,
            }
        }
    }


      const searchByContent = async(currentKeyword = null)=>{
        if(!currentKeyword ||!currentKeyword.trim()){
            return {
                success:false,
                message:"请先输入关键词"
            }
        }

        try{            
            const path = "/app/searchMyNoteContent";
            const resultA = await axios.get(path,
                {params:{keyword:currentKeyword}}
            );

            const response = resultA.data;
            if(response.success){
                addKeywordToLocalStorage(currentKeyword,"content");
            }
            return response;

        }catch(error){
            console.log("获取笔记失败",error);
            return {
                message:"查找笔记失败",
                success:false,
            }
        }
    }

    //添加关键词到历史记录中
    const addKeywordToLocalStorage = (currentKeyword,type)=>{
        try{
            const index = searchHistory.value.indexOf(currentKeyword.trim());
            //indexOf查找是否有旧的关键词，有则返回下标，无则返回-1
            if(index>-1){
                searchHistory.value.splice(index,1);
                //splice从index开始删除1个
                typeHistory.value.splice(index,1)
            }

            searchHistory.value.unshift(currentKeyword);
            typeHistory.value.unshift(type);
            //unshift插入到数组开头，push插入到数组结尾     
                   
            localStorage.setItem("searchHistory",JSON.stringify(searchHistory.value))
            localStorage.setItem("typeHistory",JSON.stringify(typeHistory.value))
            
        }catch(error){
            console.log(error,"保存关键词到本地失败")
        }
    }

    const loadSearchHistoryFromLocalStorage = ()=>{
        try{
            const resultA = localStorage.getItem("searchHistory");
            if(resultA){
                searchHistory.value = JSON.parse(resultA);
                //反转JSON
                return searchHistory.value
            }
        }catch(error){
            console.log("获取搜索历史记录失败",error);
            searchHistory.value = [];
        }
    }
    
    const loadtypeHistoryFromLocalStorage = ()=>{
        try{
            const resultA = localStorage.getItem("typeHistory");
            if(resultA){
                typeHistory.value = JSON.parse(resultA);
                //反转JSON
                return typeHistory.value
            }
        }catch(error){
            console.log("获取搜索历史记录失败",error);
            typeHistory.value = [];
        }
    }

    const removeHistoryFromLocalStorage = (currentKeyword)=>{
        try{
            const index = searchHistory.value.indexOf(currentKeyword.trim());
            //indexOf查找是否有旧的关键词，有则返回下标，无则返回-1
            if(index>-1){
                searchHistory.value.splice(index,1);
                //splice从index开始删除1个
                typeHistory.value.splice(index,1)
            }

            localStorage.setItem("searchHistory",JSON.stringify(searchHistory.value))
            localStorage.setItem("typeHistory",JSON.stringify(typeHistory.value))
        }catch(error){
            console.log(error,"删除关键词失败")

        }
    }

    return{
        searchByContent,
        searchByTitle,
        loadSearchHistoryFromLocalStorage,
        loadtypeHistoryFromLocalStorage,
        removeHistoryFromLocalStorage,

    }
})