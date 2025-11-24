// app.js
const mock = require('./utils/mock.js')

App({
  onLaunch() {
    mock.seedMockData()
  }
})
