    <script setup>
        import {Back} from '@element-plus/icons-vue'
        import {useRouter} from 'vue-router'
        const router = useRouter()
        const goBack = ()=>{
            router.push("/");
        }
        
        import { SearchNoteData } from '../stores/StoreSearchNote';
        const useSearchNoteData = SearchNoteData();
        import {ref} from 'vue'

        const keyword = ref("");
        const keywordType = ref("title");    
        const noteList = ref([]);
        
        /*
        安装依赖 npm i lodash-es
        import {debounce} from 'lodash-es'
        防抖搜索，防止输入一个词就搜索，为什么命名需要按enter键才能搜索，但是还是会出现这种清空，
        因为计算属性，如果调用了计算属性，因为计算属性会实时更新，导致一搜索就直接获取结果，
        所以设置间隔时间，防止这种情况发生
        */

        import {Search,Close,DeleteFilled,RemoveFilled,CircleClose} from '@element-plus/icons-vue'

        import {noteData} from '../stores/StoreNote';
        const useNoteData = noteData();  

        const keywordHistory = ref([]);
        const typeHistory = ref({});

        //通过搜索将搜索的记录存入noteList
        const searchByKeyword = async(k)=>{
            try{
                if(keywordType.value === 'title'){
                    const result = await useSearchNoteData.searchByTitle(k);
                    if(result.success){
                        const notes = result.data || [];
                        for(let note of notes){
                            const users = await useNoteData.getUsernameByNote(note.id);
                            note.username = users.data;
                        }

                        noteList.value = notes;
                        keywordHistory.value = useSearchNoteData.loadSearchHistoryFromLocalStorage();
                        typeHistory.value = useSearchNoteData.loadtypeHistoryFromLocalStorage();
                        //每次搜索都更新历史记录
                        showHistoryArea.value = false;
                        return{
                            message:result.message,
                            success:true,
                        }
                    }else{
                        return {
                            message:result.message,
                            success:false,
                        }
                    }
                }
                else if(keywordType.value === 'content'){
                    const result = await useSearchNoteData.searchByContent(k);
                    if(result.success){
                        const notes = result.data || [];
                        for(let note of notes){
                            const users = await useNoteData.getUsernameByNote(note.id);                        
                            note.username = users.data;
                        }
                        keywordHistory.value = useSearchNoteData.loadSearchHistoryFromLocalStorage();
                        typeHistory.value = useSearchNoteData.loadtypeHistoryFromLocalStorage();

                        noteList.value = notes;
                        showHistoryArea.value = false;
                        return{
                            message:result.message,
                            success:true,
                        }
                    }else{
                        return {
                            message:result.message,
                            success:false,
                        }
                    }
                }

                return {
                    message:"选择搜索类型失败",
                    success:false,
                }

            }catch(error){
                console.log(error,"获取笔记失败")
            }
        }

        const showHistoryArea = ref(false);     

        let clickHandler = null
        import {onMounted,onUnmounted} from 'vue'

        onMounted(() => {

            clickHandler = (event) => {
                const searchArea = document.querySelector('.header-searchArea');
                //通过css获取标签元素区域
                if (searchArea && !searchArea.contains(event.target)) {
                    //event.target为用户点击的标签元素，如果不包含则为false
                    console.log('点击了搜索区域外面，关闭历史框')
                    showHistoryArea.value = false
                }
            };

            document.addEventListener('click', clickHandler);
            /*document.addEventListener('click', clickHandler)是 给整个文档添加点击事件监听器*/
            keywordHistory.value = useSearchNoteData.loadSearchHistoryFromLocalStorage();
            //初始状态更新历史记录
            typeHistory.value = useSearchNoteData.loadtypeHistoryFromLocalStorage();

            })

        onUnmounted(() => {
            if (clickHandler) {
                document.removeEventListener('click', clickHandler)
            }
        })

        
        const getContentPreview = (content)=>{
            if(!content) return '暂无内容';
            return content.length>100?content.substring(0,100)+"...":content;
        }

        const getNoteDate = (dateTime)=>{
            return new Date(dateTime).toLocaleString('zh-CN')
            
        }

        const currentNote = ref(null);
        const showAllDialog = ref(false)
        const viewAllNote = (note)=>{
            currentNote.value = note;
            showAllDialog.value = true;
        }

        const selectHistory = async(k,index)=>{
            keywordType.value = typeHistory.value[index];
            await searchByKeyword(k);
            keyword.value = k;
        }

        const deleteHistory = (keyword)=>{
            useSearchNoteData.removeHistoryFromLocalStorage(keyword);
            keywordHistory.value = useSearchNoteData.loadSearchHistoryFromLocalStorage();
            typeHistory.value = useSearchNoteData.loadtypeHistoryFromLocalStorage();
        }
        

    </script>

    <template>
        <div class="search-page" ><!--01主页-->
            <div class="search-header" ><!--02头部-->
                <div class="header-return"><!--2x1返回键-->
                    <el-button circle @click="goBack()" class="buttonBack" >
                        <el-icon><Back/></el-icon>
                    </el-button>
                </div>

                <div class="header-searchArea" ><!--2x2搜索框+搜索+搜索类型-->
                    <div class="search-input" >
                        <el-input
                            v-model="keyword"
                            placeholder="搜索笔记..."
                            clearable
                            @keyup.enter="searchByKeyword(keyword)"
                            @click="showHistoryArea = true"
                        >
                        <!--
                            @input=""  输入触发
                            @clear=""  清除触发
                            @keyup.enter=""  回车键触发
                        -->
                        </el-input>

                        <div v-if="showHistoryArea" class="history-container" >
                                <h4>历史记录:</h4>
                                <div v-if="keywordHistory.length == 0" class="space">
                                    <span class="space-history">暂无历史记录</span>
                                </div>

                                <div class="history-list">
                                    <div 
                                    v-for="(item, index) in keywordHistory" 
                                    :key="index"
                                    class="history-item"
                                    @click="selectHistory(item,index)"
                                    >
                                    <!--
                                    item: 当前元素
                                    value: 属性值
                                    key: 属性名
                                    index: 索引
                                    -->
                                        <span class="history-text">{{ item }}</span>

                                        <div @click.stop="deleteHistory(item)">
                                        <el-icon>
                                            <CircleClose />
                                        </el-icon>
                                        </div>
                                    </div>
                                </div>
                                
                        </div>
                    </div>

                    <div class="search-area">
                        
                        <el-button class="search" @click="searchByKeyword(keyword)">
                            <el-icon :size="16" color="#E6A23C"><Search/></el-icon>
                            <span>搜索</span>
                        </el-button>
                        
                        <div class="divider-line"></div>

                        <select v-model="keywordType" class="option-input">
                            <option value="title">
                                标题搜索
                            </option>
                            <option value="content">
                                内容搜索
                            </option>
                    </select>
                    </div>
                </div>
            </div>

            <div class="body-container"><!--03.主体 -->
                <el-card
                v-for="note in noteList"
                :key="note.id"
                shadow="hover"
                class="note-card"
                @click="viewAllNote(note)
                "
                >
                    <template #header>
                        <h3 class="note-title">{{note.title}}</h3>
                        <span>作者：<i>{{note.username}}</i></span>
                    </template>

                    <div class="note-content-preview">
                        {{getContentPreview(note.content)}}
                    </div>

                    <div class="note-meta">
                        <span>发布时间:{{getNoteDate(note.createTime)}}</span><br>
                        <span>最近更新时间:{{getNoteDate(note.updateTime)}}</span>
                    </div>
                    
            
                </el-card>
                
                <el-dialog
                :title="currentNote?.title"
                v-model="showAllDialog"
                width="65%"
                class="showDialog"
                >
                    <div class="note-all-preview" style="white-space:pre-wrap;">
                        {{ currentNote?.content }}
                    </div>
                </el-dialog>
            </div>
        </div>
        
        
        
    </template>

    <style scoped>
        .search-page {
            min-height: 100vh;
            background: linear-gradient(135deg, #8bb9ea 0%, #c396f1 100%);         
            padding: 0px 20px;
        }
        .search-header {
            display: flex;
            align-items: center;
            background: white;
            position: sticky;
            z-index: 1000;
            /*z-index控制元素在Z轴（垂直于屏幕的轴）上的堆叠顺序。*/
            height:45px;

            border-radius: 4px;
            box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
            /*阴影*/
    }
        .header-return{
            flex: 0 0 auto;
            margin-left: 20px;
    }
        .buttonBack{
            width: 30px;
            height: 30px;
            font-size: 18px;
            color:black
    }
        .header-searchArea{
            flex: 1;
            display: flex;
            align-items: center;
            margin-left:350px;
        }
        .search-input{
            flex: 1;
            max-width: 450px;
            background: white;
            border: 2px solid #f8f8f8;
            border-radius: 8px;

            color: #333;
            font-size: 14px;
            font-weight: 500;
            position:relative;

        }

        .search-area{
            display: flex;
            align-items: center;

            margin-left:10px;
            padding: 8px 4px;

            border: 2px solid rgb(215, 212, 212);
            border-radius: 7px;

            height: 17px; /* 与输入框高度一致 */
            min-width:auto;
            
        }
        .option-input{
            padding: 0px 4px 0px 8px;   
            /*上，右，下，左（顺时针）*/     
            background: white;
            font-size: 14px;
            font-weight: 500;
            min-width: 90px;
            color:#c396f1;
            

            border: none ;
            outline: none !important;    
            /*浏览器默认的轮廓线*/

            appearance: none; 
            /*移除浏览器/操作系统默认的样式，这里移除下拉框箭头*/
            background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='%23409EFF'%3E%3Cpath d='M7 10l5 5 5-5z'/%3E%3C/svg%3E");
            /*自定义箭头图标*/
            background-repeat: no-repeat;
            /*静止图片重复且分布在图片上，只允许一个图片*/
            background-position: right 5px center;
            /*定位图片的位置，距右端12px，居中*/
            background-size: 16px;
            /*图标大小*/

        }

        .option-input option{
            font-weight: 500;
            background-color:#8bb9ea; 
        }

        /* 分割线样式 */
        .divider-line {
            width: 1px;           /* 线宽1像素 */
            height: 20px;         /* 高度20像素（调整这个值） */
            background-color: #e0e0e0;  /* 浅灰色 */
            margin: 0 6px;        /* 左右间距12px */
            }
        
        .search{
            padding: 0px 8px 0px 4px;   
            border: none;
            font-size: 14px;
            font-weight: 500;
            background:white;
            color:#c396f1;
            min-width: 60px; /* 最小宽度 */
        }

        .history-container{
            position: absolute;

            background: white;
            border-radius: 8px;
            box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
            /*阴影  水平偏移，垂直偏移，模糊半径*/
            margin-top: 4.5px;
            max-height: 300px;
            width:410px;
            z-index:100;

            padding:4px 5px 4px 25px;
        }

        .body-container{
            margin:10px;
            padding:15px;
            display: grid;
            /*设置为网格容器*/
            grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
            /*定义网格的列，repeat重复函数，自动填充列，minmax定义最小最  大宽度*/
            min-height:600px;
            gap: 20px;
            }

            
        .note-card {
        max-height: 270px;
        /*固定高度*/
        display: flex;
        flex-direction: column;
        /*子元素垂直排列*/
        border-radius: 10px;
        background: linear-gradient(135deg, #c6edd4 0%, #e8f0d9 100%);
        }

        .note-title{
        margin: 0;
        font-size: 16px;
        flex: 1;
        /*占据flex容器的剩余空间*/
        overflow: hidden;
        /*超出容器的内容进行隐藏*/
        text-overflow: ellipsis;
        /*文本溢出使用省略号代替*/
        white-space: nowrap;
        /*禁止换行*/
        }


        .note-content-preview {
        flex: 1;
        color: #666;
        line-height: 1.5;
        /*行高*/
        overflow: hidden;
        display: -webkit-box;
        /*旧版flex*/
        -webkit-line-clamp: 3;
        /*限制显示3行，超出部分用省略号代替*/
        -webkit-box-orient: vertical;
        /*垂直方向排列*/
        }

        .note-meta {
        margin-top: 10px;
        font-size: 12px;
        color: #999;

        }

        .note-all-preview{
        overflow-y: auto;        
        /*可滚动*/
        max-height: 300px;      
        padding: 5px;          
        line-height: 1.5;        
        /*行高*/
        font-size:20px;
        font-family: 'ZCOOL Xiao Wei',cursive;
        color:#dfa351
        }

        .font{
        font-family: 'ZCOOL Xiao Wei',cursive;
        color: #686f7d;
        }

        .showDialog{
            min-height:500px;
            font-size:25px;
            border-radius: 10px;
        }
        
        .space{
            display: flex;
            align-items: center;      /* 垂直居中 */
            margin-bottom:25px;
            margin-left:150px
        }

        .space-history{
            color: #999;
            font-size: 14px;
        }

        .history-list {
    padding:0px 0px 10px 0px;
    }

    .history-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 10px 16px;
    
    }

    .history-item:hover {
    background: #f8f9fa;
    border-left-color: #8bb9ea;
    }

    .history-text {
    font-size: 13px;
    color: #333;
    flex: 1;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    /*text-overflow: ellipsis;是用于文本溢出时显示省略号（...）的*/
    }
    </style>