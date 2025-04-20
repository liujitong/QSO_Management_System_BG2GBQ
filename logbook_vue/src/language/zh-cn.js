//中文简体语言配置
export default {
  //首页
  home: {
    title: "首页",
    logbook: "日志",
    setting: "设置",
  },
  //设置
  setting: {
    title: "设置",
    logout: "退出登录",
    logout_confirm: "确定退出登录吗？",
    logout_success: "退出登录成功",
    logout_fail: "退出登录失败",
    logout_fail_msg: "退出登录失败，请重试",
    logout_fail_msg_network: "网络错误，请重试",
    logout_fail_msg_server: "服务器错误，请重试",
  },
  //注册
  register: {
    title: "注册",
    subtitle: "欢迎注册BG2GBQ通联日志管理系统账号",
    username: "用户名",
    nickname: "昵称",
    password: "密码",
    email: "邮箱",
    email_code: "邮箱验证码",
    sendEmailCode: "获取验证码",
    password_confirm: "确认密码",
    registerButton: "注册",
    register_success: "注册成功",
    register_fail: "注册失败",
    already_have_account: "已有账号，去",
    login: "登录",
    register_fail_msg: "注册失败，请重试",
    register_fail_msg_network: "网络错误，请重试",
    register_fail_msg_server: "服务器错误，请重试",
    email_registered: "该邮箱已注册",
    has_sent: "已发送验证码，请勿重复发送",
    send_error: "发送失败，请检查邮箱是否正确，或联系管理员",
    send_successfully: "发送成功，请查看邮箱，并检查垃圾箱",
    verificationCode_error: "验证码错误或已过期，请重试",
    username_registered: "该用户名已注册",
    rigister_success_tip: "注册成功，欢迎注册BG2GBQ通联日志管理系统",
    confirm_toLogin: "跳转登录",
    cancel: "取消",
    email_tip: "请输入正确的邮箱",
    password_tip: "密码长度为6-20位",
    password_confirm_tip: "两次密码不一致",
    email_code_tip: "验证码为6位数字",
    waiting: "请等候",
    register_success_tip: "注册成功，欢迎注册BG2GBQ通联日志管理系统",
    confirm: "确定",
  },
  //时间
  times: {
    day: "天",
    hour: "小时",
    minute: "分",
    second: "秒",
  },
  //登录
  login: {
    title: "登录",
    welcomeMessage: "欢迎使用BG2GBQ通联日志管理系统",
    username: "用户名",
    password: "密码",
    register: "注册",
    loginButton: "提交",
    cancel: "取消",
    noAccount: "没有账号，去",
    loginSuccess: "登录成功",
    loginFailed: "登录失败",
    serverError: "服务器错误，请重试",
    usernameOrPasswordError: "用户名或密码错误",
  },
  userInfo: {
    loginFist: "请先登录",
    title: "个人信息",
    username: "用户名",
    nickname: "昵称",
    email: "邮箱",
    userId: "用户ID",
    group: "用户组",
    admin: "管理员",
    normalUser: "普通用户",
    unkown: "未知",
  },
  user: {
    home: "首页",
    dashboard: "数据看板",
    infoMaintenance: "用户信息维护",
    cardExchange: "卡片交换管理",
    editInfo: "编辑信息",
    addressMaintenance: "地址信息维护",
    callsignManagement: "呼号绑定管理",
    logout: "退出登录",
  },
  userAddr: {
    title: "地址信息",
    EditTitle: "编辑地址信息",
    UserID: "用户ID",
    Name: "姓名",
    TelephoneNumber: "电话号码",
    Addr: "地址",
    Zipcode: "邮编",
    Recipient: "收件人",
    EnterRecipientName: "请输入收件人姓名",
    ContactNumber: "联系电话",
    EnterContactNumber: "请输入联系电话",
    Address: "地址",
    EnterAddress: "请输入地址",
    ZipCode: "邮编",
    EnterZipCode: "请输入邮编",
    Cancel: "取消",
    Confirm: "确定",
    NoData: "无数据",
    FetchSuccess: "获取成功",
    EditSuccess: "编辑成功",
    confirmEditTips: "确认要修改地址信息吗？",
    tips: "提示",
    CancelEdit: "取消编辑",
  },
  userHome: {
    selectCallsign: "呼号",
    selectCallsignPlaceholder: "请输入呼号",
    dashboardTitle: "BG2GBQ的通联日志管理系统仪表板（普通用户）",
    selectedCallsign: "已选呼号",
    qslSendTitle: "卡片在途数目",
    qslSignTitle: "卡片已签收数目",
    qslRecvTitle: "卡片已接收数目",
    qsoTotalTitle: "QSO总数",
    time: "时间",
    device: "设备",
    rst: "信号报告",
    qth: "QTH",
    grid: "QTH网格",
    qslSend: "QSL在途中",
    qslSign: "已签收QSL",
    qslhasSend: "已发送QSL",
    qslReceive: "QSL接收",
    qslhasRecv: "已接收QSL",
    deviceId: "设备ID",
    station: "台站地址",
    watt: "功率",
    freq: "频率",
    mode: "模式",
    qslInfo: "卡片邮寄信息",
    note: "备注",
    mailTrackInfo: "邮件追踪信息",
    mailWay: "邮寄方式",
    noInfo: "无信息",
    mailNo: "邮件编号",
    mailTrack: "卡片追踪",
    mailTrackTitle: "卡片邮寄状况信息",
    confirm: "确认",
    freqInfo: "频率信息",
    freqSend: "发送频率",
    freqReceive: "接收频率",
    freqMode: "频率模式",
    freqError: "频率错误",
    freqTitle: "频率标题",
    stationInfo: "台站名称",
    stationQth: "台站QTH",
    stationGrid: "台站网格",
    stationNote: "备注",
    stationTitle: "台站信息",
    stationError: "电台错误",
    deviceName: "设备名称",
    deviceDno: "设备编号",
    deviceTitle: "设备信息",
    deviceError: "设备错误",
  },
  userCallsignLink: {
    boundCallsigns: "你账号下绑定的呼号",
    pendingApplications: "正在申请的呼号绑定",
    limitedRecords: "(仅显示最近10条记录，如需更多请联系管理员)",
    applyButton: "呼号绑定申请",
    applyDialogTitle: "呼号绑定申请",
    callsignLabel: "呼号",
    placeholderCallsign: "请输入呼号",
    cancelButton: "取消",
    confirmButton: "确认",
    adminEmail: "网站管理员邮箱",
    latestProcessTime: "最新处理时间",
    statusLabel: "状态",
    status: {
      pending: "未审核",
      approved: "已通过",
      rejected: "已拒绝",
    },
    messages: {
      emptyCallsign: "请输入呼号",
      applySuccess: "呼号绑定申请成功",
      applyFailed: "呼号绑定申请失败",
      applyExist: "该呼号已存在申请",
    },
  },
  userCardExchangeView: {
    // 页面标题
    title: "卡片管理",
    
    // 选择框相关
    selectCallsign: "请选择呼号",
    selectPlaceholder: "请选择呼号",
    selectRequired: "请先选择呼号",
    
    // 表格列标题
    table: {
      callsign: "呼号",
      receiveStatus: "来卡状态",
      sendStatus: "发卡状态",
      lastUpdateTime: "最新更新时间",
      receivedCount: "收到卡片数量",
    },
    
    // 状态标签文本
    status: {
      receive: {
        notReceived: "未收",
        received: "已收",
      },
      send: {
        notSent: "未发卡",
        sent: "已发卡",
        noNeed: "无需发卡",
      },
      noRecord: "未记录",
    },
    
    // 提示信息
    messages: {
      noCallsignBound: "您还没有绑定呼号，请先绑定呼号",
      noData: "暂无数据",
    },
    
    // 分页相关（可选，如果需要国际化）
    pagination: {
      total: "共 {total} 条",
    },
  },
  logbook: {
    // 表格列标题
    columns: {
      callsign: '呼号',
      time: '北京时间',
      freq: '频率',
      mode: '模式',
      deviceId: '我的设备',
      region: '国家或地区',
      qslSend: 'QSL发送状态',
      qslReceive: 'QSL接收状态'
    },
    
    // 状态标签文本
    qslStatus: {
      send: {
        1: '未发送',
        2: '已发送',
        3: '已签收',
        0: '无需卡片',
        4: '先前已发'
      },
      receive: {
        0: '未收到',
        1: '已收到',
        2: '先前已收'
      }
    },
    
    // 提示信息
    messages: {
      noDeviceInfo: '未查询到设备信息',
      noFreqInfo: '未查询到频率信息',
      closeAlert: '关闭查看窗口',
      confirmButtonText: '确定'
    },
    
    // 弹窗标题
    dialogTitles: {
      deviceInfo: '设备信息',
      freqInfo: '频率信息'
    },
    
    // 设备详情字段
    deviceFields: {
      id: '设备ID',
      name: '设备名称'
    },
    
    // 频率详情字段
    freqFields: {
      name: '名称',
      freqS: '发送频率',
      freqR: '接收频率',
      mode: '模式',
      note: '备注'
    },
    
    // 其他静态文本
    common: {
      welcome: '欢迎使用BG2GBQ的通联日志管理系统',
      systemDesc: '本系统用于记录通信日志，管理设备信息，发送QSL卡片',
      noData: '暂无数据',
      watermark: 'BG2GBQ通联日志管理系统'
    }
  },
  header: {
    title: 'BG2GBQ的通联日志管理系统',
    menu: {
      logout: '退出登录',
      login: '登录',
      profile: '个人中心'
    },
    user: {
      guest: '游客',
      placeholder: '点击进入个人中心'
    },
    tooltip: {
      logoutConfirm: '确定要退出登录吗？'
    }
  }

};