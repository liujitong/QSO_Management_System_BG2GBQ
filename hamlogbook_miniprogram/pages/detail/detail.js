// 初始化数据
Page({
  data: {
    log: {
      callsing:'',
    },
    id: '1'
  },
  onLoad: function () {
    // wx.get(
    //   {
    //     url: 'http://localhost:8089/',
    //   }
    // )
    wx.request({
      url: 'http://localhost:8089/log/getById_int?id=' + this.data.id,
      success: (res) => {
        console.log(res.data.data)
        this.setData({
          log: res.data.data
        })
      }
    })
  }

})