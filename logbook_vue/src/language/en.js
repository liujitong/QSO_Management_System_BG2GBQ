// English language package
export default {
  // Home
  home: {
    title: "Home",
    logbook: "Logbook",
    setting: "Settings",
  },
  // Settings
  setting: {
    title: "Settings",
    logout: "Logout",
    logout_confirm: "Are you sure you want to logout?",
    logout_success: "Logout successful",
    logout_fail: "Logout failed",
    logout_fail_msg: "Logout failed, please try again",
    logout_fail_msg_network: "Network error, please try again",
    logout_fail_msg_server: "Server error, please try again",
  },
  // Register
  register: {
    title: "Register",
    subtitle: "Welcome to register for a Ham Radio Logbook Management System account",
    username: "Username",
    nickname: "Nickname",
    password: "Password",
    email: "Email",
    email_code: "Email verification code",
    sendEmailCode: "Get verification code",
    password_confirm: "Confirm password",
    registerButton: "Register",
    register_success: "Registration successful",
    register_fail: "Registration failed",
    already_have_account: "Already have an account, go to",
    login: "Login",
    register_fail_msg: "Registration failed, please try again",
    register_fail_msg_network: "Network error, please try again",
    register_fail_msg_server: "Server error, please try again",
    email_registered: "This email is already registered",
    has_sent: "Verification code has been sent, please do not resend",
    send_error: "Sending failed, please check if the email is correct, or contact the administrator",
    send_successfully: "Sent successfully, please check your email, and check the spam folder",
    verificationCode_error: "Verification code error or expired, please try again",
    username_registered: "This username is already registered",
    rigister_success_tip: "Registration successful, welcome to Ham Radio Logbook Management System",
    confirm_toLogin: "Go to login",
    cancel: "Cancel",
    email_tip: "Please enter a valid email",
    password_tip: "Password length is 6-20 characters",
    password_confirm_tip: "Passwords do not match",
    email_code_tip: "Verification code is 6 digits",
    waiting: "Please wait",
    register_success_tip:"Registration successful, welcome to Ham Radio Logbook Management System",
    confirm:"Confirm",
  },
  times: {
    day: "d",
    hour: "h",
    minute: "m",
    second: "s"
  },
  // Login
  login:{
    title:"Login",
    welcomeMessage:"Welcome to Ham Radio Logbook Management System",
    username:"Username",
    password:"Password",
    register:"Register",
    submit:"Submit",
    loginButton:'Submit',
    noAccount:"No account, go to",
    loginSuccess:"Login success",
    loginFailed:"Login failed",
    serverError:"Server error, please try again",
    usernameOrPasswordError:"Username or password error",
  },
  userInfo:{
    loginFist:"Please login first",
    title:"Personal information",
    username:"Username",
    nickname:"Nickname",
    email:"Email",
    userId:"User ID",
    group:"User group",
    admin:"Administrator",
    normalUser:"Normal user",
    unkown:"Unknown"
  },
  user:{
    home:"Home",
    dashboard:"Data board",
    infoMaintenance:'User information maintenance',
    cardExchange:'Card exchange management',
    editInfo:'Edit information',
    addressMaintenance:'Address information maintenance',
    callsignManagement:'Callsign binding management',

    logout:"Logout",
  },
  userAddr:{
    title:"Address information",
    EditTitle: "Edit address information",
    UserID: "User ID",
    Name: "Name",
    TelephoneNumber: "Telephone number",
    Addr: "Address",
    Zipcode: "Zip code",
    Recipient: "Recipient",
    EnterRecipientName: "Please enter recipient name",
    ContactNumber: "Contact number",
    EnterContactNumber: "Please enter contact number",
    Address: "Address",
    EnterAddress: "Please enter address",
    ZipCode: "Zip code",
    EnterZipCode: "Please enter zip code",
    Cancel: "Cancel",
    Confirm: "Confirm",
    NoData: "No data",
    FetchSuccess: "Fetch success",
    EditSuccess: "Edit success",
    confirmEditTips: "Are you sure you want to edit the address information?",
    tips: "Tips",
    CancelEdit: "Cancel edit"
  },
  userHome: {
    selectCallsign: "Callsign",
    selectCallsignPlaceholder: "Please select a callsign",
    dashboardTitle: "Ham Radio Logbook Management System Dashboard",
    selectedCallsign: "Selected Callsign",
    qslSendTitle: "Cards in Transit",
    qslSignTitle: "Cards Signed",
    qslRecvTitle: "Cards Received",
    qsoTotalTitle: "Total QSO",
    time: "Time",
    device: "Device",
    rst: "Signal Report",
    qth: "QTH",
    grid: "Grid",
    qslSend: "QSL in Transit",
    qslSign: "Signed QSL",
    qslhasSend: "QSL Sent",
    qslReceive: "QSL Received",
    qslhasRecv: "QSL Received",
    deviceId: "Device ID",
    station: "Station",
    watt: "Power",
    freq: "Frequency",
    mode: "Mode",
    qslInfo: "Card Mailing Information",
    note: "Note",
    mailTrackInfo: "Mail Tracking Information",
    mailWay: "Mailing Method",
    noInfo: "No Information",
    mailNo: "Tracking Number",
    mailTrack: "Card Tracking",
    mailTrackTitle: "Card Mailing Status",
    confirm: "Confirm",
    freqInfo: "Frequency Information",
    freqSend: "Transmit Frequency",
    freqReceive: "Receive Frequency",
    freqMode: "Frequency Mode",
    freqError: "Frequency Error",
    freqTitle: "Frequency Details",
    stationInfo: "Station Name",
    stationQth: "Station QTH",
    stationGrid: "Station Grid",
    stationNote: "Note",
    stationTitle: "Station Information",
    stationError: "Station Error",
    deviceName: "Device Name",
    deviceDno: "Device Number",
    deviceTitle: "Device Information",
    deviceError: "Device Error",
  },
  userCallsignLink: {
    boundCallsigns: "Bound Callsigns",
    pendingApplications: "Pending Callsign Applications",
    limitedRecords: "(Displaying latest 10 records. Contact admin for more.)",
    applyButton: "Apply for Callsign Binding",
    applyDialogTitle: "Callsign Binding Application",
    callsignLabel: "Callsign",
    placeholderCallsign: "Enter callsign",
    cancelButton: "Cancel",
    confirmButton: "Confirm",
    adminEmail: "Admin Email",
    latestProcessTime: "Latest processing time",
    statusLabel: "Status",
    status: {
      pending: "Pending",
      approved: "Approved",
      rejected: "Rejected",
    },
    messages: {
      emptyCallsign: "Please enter a callsign",
      applySuccess: "Callsign application submitted successfully",
      applyFailed: "Failed to submit callsign application",
      applyExist: "This callsign already has a pending application",
    },
  },
  userCardExchangeView: {
    title: "Card Management",
    selectCallsign: "Please select callsign",
    selectPlaceholder: "Please select callsign",
    selectRequired: "Please select a callsign first",
    table: {
      callsign: "Callsign",
      receiveStatus: "Receive Status",
      sendStatus: "Send Status",
      lastUpdateTime: "Last Update Time",
      receivedCount: "Received Card Count",
    },
    status: {
      receive: {
        notReceived: "Not Received",
        received: "Received",
      },
      send: {
        notSent: "Not Sent",
        sent: "Sent",
        noNeed: "No Need",
      },
      noRecord: "No Record",
    },
    messages: {
      noCallsignBound: "You have not bound a callsign yet, please bind a callsign first",
      noData: "No data available",
    },
    pagination: {
      total: "Total {total} items",
    },
  },
  logbook: {
    columns: {
      callsign: 'Callsign',
      time: 'Local Time',
      freq: 'Frequency',
      mode: 'Mode',
      deviceId: 'My Device',
      region: 'Country/Region',
      qslSend: 'QSL Send Status',
      qslReceive: 'QSL Receive Status'
    },
    qslStatus: {
      send: {
        1: 'Not Sent',
        2: 'Sent',
        3: 'Signed',
        0: 'No Card Needed',
        4: 'Previously Sent'
      },
      receive: {
        0: 'Not Received',
        1: 'Received',
        2: 'Previously Received'
      }
    },
    messages: {
      noDeviceInfo: 'No device information found',
      noFreqInfo: 'No frequency information found',
      closeAlert: 'Close',
      confirmButtonText: 'Confirm'
    },
    dialogTitles: {
      deviceInfo: 'Device Information',
      freqInfo: 'Frequency Information'
    },
    deviceFields: {
      id: 'Device ID',
      name: 'Device Name'
    },
    freqFields: {
      name: 'Name',
      freqS: 'Transmit Frequency',
      freqR: 'Receive Frequency',
      mode: 'Mode',
      note: 'Note'
    },
    common: {
      welcome: 'Welcome to Amateur Radio QSO Log Digital Management Platform',
      systemDesc: 'This system is used to record communication logs, manage device information, and send QSL cards',
      noData: 'No data available',
      watermark: 'Amateur Radio QSO Log Digital Management Platform'
    }
  },
  header: {
    title: "Amateur Radio QSO Log Digital Management Platform",
    menu: {
      logout: "Logout",
      login: "Login",
      profile: "Profile"
    },
    user: {
      guest: "Guest",
      placeholder: "Click to enter profile"
    },
    tooltip: {
      logoutConfirm: "Are you sure you want to logout?"
    }
  }

}
