<script setup>
import {noteData} from '../stores/StoreNote'
const useNoteData = noteData()
/*pinia数据*/

import {ref,onMounted,reactive} from 'vue'
import {ElMessage,ElMessageBox} from 'element-plus'
/*ElMessage是消息提示(悬浮窗)，ElmessageBox是消息对话框
ElMessage：
success('创建成功')  // 显示绿色成功提示
error(result.message)  // 显示红色错误提示
warning('请输入标题')  // 显示黄色警告

ElMessageBox：
confirm('确定要删除吗？', '提示', { type: 'warning' })  //确认框
prompt('请输入笔记标题', '导入笔记', { })  //输入框
alert('操作完成', '提示')  //消息框
*/

const isEditing = ref(false)
/*编辑还是新建*/
const showCreateDialog = ref(false)
/*显示 创建编辑对话框 或隐藏*/
const saving = ref(false)
/*保存与否*/
const showAllDialog = ref(false)
/*显示详细的笔记内容*/
const currentNote = ref(null)
/*当前点击的笔记*/

const noteForm = reactive({
    id:null,
    title:'',
    content:''
})
/*存储 新建或编辑笔记时表单的数据
对象和类用reactive，reactive不需要用value，只有ref需要用value
*/

onMounted(()=>{
    useNoteData.getMyNotes();
})
/*onMounted在页面打开时运行*/

const beforeImport = (file)=>{
    /*file是 before-upload事件回调函数的默认参数，是 Element Plus 自动传入的文件对象！*/
    const isTextFile = file.name.endsWith('.txt')||file.name.endsWith('.md');
    /*判断文件格式是否符合txt和md文件格式*/

    if(!isTextFile){
        ElMessage.error("格式错误！");
        return false;
    }

    ElMessageBox.prompt("请输入笔记标题","导入笔记",{
        confirmButtonText:'导入',
        cancelButtonText:'取消',
        inputValue:file.name.replace(/\.(txt|md)$/,'')
    /*value是 ElMessageBox.prompt()返回的对象中的属性名，这里的{}是解构表达式*/
    }).then(({value})=>{
        importNote(file,value)
    }).catch(()=>{

    })
    /*
    第一个参数：提示文字
    第二个参数：对话框标题
    confirmButtonText属性：确认按钮的替换文本
    canceButtonText属性:取消按钮的替换文本
    inputValue属性：对话框输入框的默认值
    */
    /*导入按钮调用then方法，取消按钮调用catch方法*/
    return false;
    /*这里return false是为了阻止自动上传*/

}

const importNote = async(file,title)=>{
    const result = await useNoteData.importFileToMyNote(file,title)
    if(result.success){
        ElMessage.success("导入成功")
    }
    else{
        ElMessage.error(result.message)
    }
}

const editNote = (note)=>{
    noteForm.id = note.id;
    noteForm.title = note.title;
    noteForm.content = note.content;
    /*这里将后端传入回来的note笔记数据，放入noteForm这个类中进行操作*/

    isEditing.value = true;
    showCreateDialog.value = true;
}

const deleteNote = (noteId)=>{
    ElMessageBox.confirm("确定要删除该笔记？","提示",{
        type:'warning',
        confirmButtonText: '删除',
        cancelButtonText: '取消',
    }).then(()=>{
        return useNoteData.deleteMyNote(noteId)
    }).then((result)=>{
        if(result.success){
            ElMessage.success("删除成功")
        }else{
            ElMessage.error(result.message)
        }
    }).catch(()=>{

    })
    /*注意一点：两个then使用时，前一个then的返回值，自动成为后一个then的参数，不需要自定义*/
}
/*注意搭配：
async+await+try-catch 这是一个搭配
then+catch 这是另外一个搭配
不能混搭
*/

const viewAllNote = (note)=>{
    currentNote.value = note;
    showAllDialog.value = true;
}

const getContentPreview = (content)=>{
    if(!content) return '暂无内容';
    return content.length>100?content.substring(0,100)+"...":content;
    /*仅仅作为预览部分笔记内容*/
}

const getNoteDate = (dateTime)=>{
    return new Date(dateTime).toLocaleString('zh-CN')
    /*
        new Date(String)  将字符串转为Date对象
        toLocaleString('zh-CN')  格式化为中文格式
      */
}

const saveNote = async()=>{
    if(!noteForm.title.trim()){
        ElMessage.warning("请输入标题");
        return false
    }
    saving.value = true;
    try{
        /*编辑或者新建*/
        let result;
        if(isEditing.value){
            result = await useNoteData.updateMyNote(noteForm.id,noteForm.title,noteForm.content)
        }else{
            result = await useNoteData.createMyNote(noteForm.title,noteForm.content)
        }

        if(result.success){
            ElMessage.success(isEditing.value?'更新成功':'创建成功');
            showCreateDialog.value = false;
            reSetNoteForm();
        }else{
            ElMessage.error(result.message)
        }
    }finally{
        saving.value = false;
    }
}

const reSetNoteForm = ()=>{
    noteForm.id = null;
    noteForm.content = '';
    noteForm.title = '';
    isEditing.value = false;
}

import {Delete,Edit} from '@element-plus/icons-vue'
import {useRouter} from 'vue-router'
const router = useRouter()
const returnHome = ()=>{
    router.push("/Home")
}

//vTabEvent和hanleTabkey是实现tab键功能的第一种方法，项目选择第二种
const vTabEvent = {
    mounted(el){
        el.addEventListener('keydown',handleTabKey);
    },
    /*挂载el时运行mounted自定义方法，el是dom元素(也就是标签)，这里el代表textarea
    keydown按键按下时 
    keyup按键弹起
    click点击
    dblclick双击
    实现方法
    */
    unmounted(el){
        el.removeEventListener('keydown',handleTabKey);
    }   
}

const handleTabKey = (e)=>{
    if(e.key === 'Tab'){
        /*e是浏览器传入的参数，Event对象
        key传入按回来的键
        */
       /*Tab首字母必须大写，tab是错误的*/
        e.preventDefault();
        /*阻止默认行为*/

        const start = e.target.selectionStart
        /*target是触发事件的元素，也就是返回的<textarea>标签*/
        const end = e.target.selectionEnd
        const value = e.target.value
        /*selectionStart光标开始下标
        selectionEnd光标结束的下标
        value是文本内容
        */

        e.target.value = value.substring(0, start) + '\t' + value.substring(end);
        /*\t是tab键的字符*/
        
        e.target.selectionStart = e.target.selectionEnd = start + 1;
        /*光标不同只在选中一段文字或者一个单词才会出现，
        一般情况来说，开始的光标和结束的光标是一样的
        */

        e.target.dispatchEvent(new Event('input'))
        /*dispatchEvent自动触发事件，
        new Event('input')是更新所有input标签的对象
        */
    }
}

//tabEvent是实现tab功能的第二种方法，项目选用的是该方法
const tabEvent = (e)=>{
    if(e.key === 'Tab'){
        /*e是浏览器传入的参数，Event对象
        key传入按回来的键
        */
       /*Tab首字母必须大写，tab是错误的*/
        e.preventDefault();
        /*阻止默认行为*/

        const start = e.target.selectionStart
        /*target是触发事件的元素，也就是返回的<textarea>标签*/
        const end = e.target.selectionEnd
        const value = e.target.value
        /*selectionStart光标开始下标
        selectionEnd光标结束的下标
        value是文本内容
        */

        e.target.value = value.substring(0, start) + '\t' + value.substring(end);
        /*\t是tab键的字符*/
        
        e.target.selectionStart = e.target.selectionEnd = start + 1;
        /*光标不同只在选中一段文字或者一个单词才会出现，
        一般情况来说，开始的光标和结束的光标是一样的
        */

        e.target.dispatchEvent(new Event('input'))
        /*dispatchEvent自动触发事件，
        new Event('input')是更新所有input标签的对象
        */
    }
}

</script>

<template>
  <div class="note-list">
    <!--
    el-icon-document 文档图标
    el-icon-plus 添加图标
    el-icon-upload 导入图标
    el-icon-edit 编辑图标
    el-icon-delete 删除图标
    都属于element-plus自带的关于重定义i标签的class-->

    
    <div class="header">
        <h2>我的笔记</h2>
        <div class="action">
            <!--01.新建笔记功能-->
            <el-button type="warning" round @click="showCreateDialog=true">
                <!--
                @click="showCreateDialog=true" 打开新建笔记的对话框
                对应后面的 v-model="showCreateDialog"
                -->
            <i class="el-icon-plus">新建笔记</i>
            </el-button>

            <!--02.导入笔记功能-->
            <el-upload
            action=""
            :show-file-list="false"
            :before-upload="beforeImport"
            accept=".txt,.md"
            class="ml-5"
            >
            <!--
            action=""  上传地址，空白默认自定义上传
            :show-file-list="false"  是否显示已选择文件列表
            :before-upload="berforeImport"  绑定该方法，在选择文件且上传之前调用方法
            accept=".txt,.md"  选择文件类型
            -->
             <el-button type="warning" round>
                <i class="el-icon-upload">导入笔记</i>
            </el-button>

            </el-upload>

            <el-link
                class="link"
                @click="returnHome"
                >
                    返回主页
            </el-link>

        </div>
    </div>

    <div v-loading="useNoteData.loading" class="notes-container">
        <!--v-loading是属于element-plus的加载指令，返回true时显示全局或者局部加载动画-->
        <!--03.笔记为空时的页面-->
        <div v-if="useNoteData.notes.length===0" class="empty-state">
            <i class="el-icon-document" style="font-size: 48px; color: #909399;"></i>
            <p><i>还没有笔记！创建你的第一份笔记吧！</i></p>
        </div>

        <!--04.笔记不为空时的页面-->
        <div v-else class="notes-grid">
            <el-card
            v-for="note in useNoteData.notes"
            :key="note.id"
            shadow="hover"
            class="note-card"
            @click="viewAllNote(note)"
            >
                <!--具有边框，阴影，圆角的div标签
                :key="note.id"  唯一标识
                shadow="hover"  鼠标悬停(hover)在卡片上时显示阴影效果
                -->
                <!--04x1.单个笔记卡片组件之题目展示，编辑，删除功能-->
                <template #header>
                    <!--可以看作高效div，暂时没看出用处在哪-->
                    <div class="card-header">
                        <h3 class="note-title">{{note.title}}</h3>
                        <div class="card-action">
                            <div class="margin-left:px'">
                                <el-button text @click.stop="editNote(note)">
                                <el-icon><Edit /></el-icon>
                                <i class="font" style="font-size:18px;">编辑</i>
                                <!--这里需要stop是因为会发生事件冒泡问题
                                当子事件点击时，会传递到父事件的click，相当于父事件的click事件执行了
                                可以用stop阻止事件冒泡问题
                                -->    
                                </el-button>
                            </div>

                            <div>
                                <el-button text @click.stop="deleteNote(note.id)">
                                    <el-icon><Delete /></el-icon>
                                    <i class="font" style="font-size:18px;">删除</i>
                                </el-button>
                            </div>
                        </div>
                    </div>

                </template>
                <!--04x2.单个笔记卡片组件之预览笔记功能-->
                <div class="note-content-preview">
                    {{getContentPreview(note.content)}}
                </div>

                <!--04x3.单个笔记卡片组件之时间更新功能-->
                <div class="note-meta">
                    <span>更新时间:{{getNoteDate(note.updateTime)}}</span>
                </div>

            </el-card>
        </div>
    </div>

    <!--05.笔记编辑或新建-->
     <el-dialog
      :title="isEditing ? '编辑笔记' : '新建笔记'"
      v-model="showCreateDialog"
      width="80%"
      @close="reSetNoteForm()"
    >
    <!--
    dialog对话框组件，弹出模块窗口
    v-model="showCreateDialog"  返回true标签才会作用
    :title="isEditing ? '编辑笔记' : '新建笔记'"  动态标题
    width="80%"  对话框宽度 
    -->
        <el-form
        :model="noteForm"
        label-width="80px"
        >
        <!--
        :model="noteForm"  双向绑定，:model是整体绑定(没用)，v-model是字段绑定
        lable-width="80px"  标签宽度
        -->
            <el-form-item
            label="标题"
            >
            <!--
            label="标题"  表单字段的名称    
            -->
            <el-input
            v-model="noteForm.title"
            placeholder="请输入标题"
            >
            </el-input>
            </el-form-item>

            <el-form-item
            label="内容">
            <el-input
            v-model="noteForm.content"
            type="textarea"
            :rows="20"
            placeholder="请编辑内容"
            @keydown="tabEvent"
            >
            <!--
            :rows="20"  显示行高度   
            placeholder="请编辑内容"  占位提示文本

            v-tab-event是vue自定义指令语法：
            格式:v-xxx-yyy==>寻找vXxxYyy类==>类里面实现钩子函数==>自动实现钩子函数

            @keydown=""  直接实现按下键的方法
            -->
            </el-input>
            </el-form-item>

        </el-form>

        <template #footer>
            <el-button @click="()=>{
                showCreateDialog = false;
                 reSetNoteForm();
            }">
                取消
            </el-button>
            <el-button type="warning" round @click="saveNote" :loading="saving">
                <!--:loading="saving"  这里是按钮加载状态，true不可点击，false可点击-->
                {{ isEditing ? '更新':'创建' }}
            </el-button>
        </template>

    </el-dialog>


    <el-dialog
    :title="currentNote?.title"
    v-model="showAllDialog"
    width="65%"
    class="showDialog"
    >
    <!--这里的?.是可选链操作符，若currentNote存在取title，不存在返回undefined-->
        <div class="note-all-preview" style="white-space:pre-wrap;">
            {{ currentNote?.content }}
        </div>
    </el-dialog>
    <!--
    white-space:属性
    normal  所有空格换行被压缩为一个空格 自动换行
    pre-line  换行符保留 自动换行
    pre-wrap  换行，tab，空格保留 自动换行
    pre  换行，tab，空格保留 不自动换行
    nowrap  所有空格换行被压缩为一个空格 不自动换行
    -->

  </div>

</template>


<style>
.note-list{
    padding:20px;
}
/*--padding内边距*/

.header{
    display:flex;
    /*默认排列为横向,flex布局*/
    align-items: center;
    /*垂直方向居中对齐，必须在flex前提下使用，align是对齐的意思*/
    margin-bottom: 20px;
    /*元素下边添加外边距*/
    white-space: nowrap; 

}


.action{
  display: flex;
  gap: 10px;
  /*设置子元素之间的间距*/
  margin-left:1000px;
  white-space: nowrap; 

}

.notes-container {
  min-height: 400px;           
  /* 最小高度，避免内容太少时页面塌陷 */
  position: relative;          
  background-color: #f8f9fa; 
  border-radius: 8px;          
  padding: 20px;               
  margin-top: 20px;            
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);  
  /* 轻微阴影，参数含义：阴影水平偏移，阴影垂直偏移，阴影模糊程度，颜色+透明度 */
}

.empty-state {
  text-align: center;
  /*文本水平方向居中对齐*/
  padding: 60px 0;
  color: #909399;
}

.notes-grid {
  display: grid;
  /*设置为网格容器*/
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  /*定义网格的列，repeat重复函数，自动填充列，minmax定义最小最  大宽度*/
  min-height:500px;
  gap: 20px;  
}

.note-card {
  max-height: 210px;
  /*固定高度*/
  display: flex;
  flex-direction: column;
  /*子元素垂直排列*/
  border-radius: 10px;
  background: linear-gradient(135deg, #bbe0ea 0%, #e6d0e4 100%);

}

.card-header{
  display: flex;
  justify-content: space-between;
  align-items: center;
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

.card-action{
  display: flex;
  margin-left:-10px;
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

.link{
    text-decoration: underline;
    color:rgba(12, 120, 204, 0.9);
    justify-content: flex-end;
    white-space: nowrap; 
    margin-left:70px;
}

</style>

