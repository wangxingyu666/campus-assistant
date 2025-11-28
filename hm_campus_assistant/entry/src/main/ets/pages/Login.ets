import { ApiService, LoginRequest, RegisterRequest } from '../utils/ApiService';
import { StorageUtil } from '../utils/StorageUtil';
import router from '@ohos.router';
import common from '@ohos.app.ability.common';

/**
 * 登录页面
 */
@Entry
@Component
struct Login {
  // 用户名
  @State username: string = '';
  // 密码
  @State password: string = '';
  // 手机号（注册用）
  @State phone: string = '';
  // 加载状态
  @State loading: boolean = false;
  // 是否为注册模式
  @State isRegister: boolean = false;
  // 错误提示
  @State errorMessage: string = '';

  aboutToAppear() {
    // 初始化存储工具
    const context = getContext(this) as common.UIAbilityContext;
    if (context) {
      StorageUtil.init(context);
    }
  }

  build() {
    Column() {
      // Logo 区域
      Column() {
        Text('智能校园助手')
          .fontSize(32)
          .fontWeight(FontWeight.Bold)
          .fontColor('#333333')
          .margin({ bottom: 10 })

        Text(this.isRegister ? '注册账号' : '欢迎登录')
          .fontSize(16)
          .fontColor('#666666')
      }
      .width('100%')
      .height(200)
      .justifyContent(FlexAlign.Center)

      // 表单区域
      Column() {
        // 用户名输入框
        TextInput({ placeholder: '请输入用户名' })
          .width('100%')
          .height(50)
          .backgroundColor('#F5F5F5')
          .borderRadius(8)
          .padding({ left: 15, right: 15 })
          .onChange((value: string) => {
            this.username = value;
            this.errorMessage = '';
          })
          .margin({ bottom: 15 })

        // 密码输入框
        TextInput({ placeholder: '请输入密码' })
          .type(InputType.Password)
          .width('100%')
          .height(50)
          .backgroundColor('#F5F5F5')
          .borderRadius(8)
          .padding({ left: 15, right: 15 })
          .onChange((value: string) => {
            this.password = value;
            this.errorMessage = '';
          })
          .margin({ bottom: 15 })

        // 手机号输入框（注册时显示）
        if (this.isRegister) {
          TextInput({ placeholder: '请输入手机号' })
            .type(InputType.PhoneNumber)
            .width('100%')
            .height(50)
            .backgroundColor('#F5F5F5')
            .borderRadius(8)
            .padding({ left: 15, right: 15 })
            .onChange((value: string) => {
              this.phone = value;
              this.errorMessage = '';
            })
            .margin({ bottom: 15 })
        }

        // 错误提示
        if (this.errorMessage) {
          Text(this.errorMessage)
            .fontSize(12)
            .fontColor('#FF4444')
            .width('100%')
            .textAlign(TextAlign.Start)
            .margin({ bottom: 10 })
        }

        // 登录/注册按钮
        Button(this.isRegister ? '注册' : '登录')
          .width('100%')
          .height(50)
          .fontSize(16)
          .fontWeight(FontWeight.Medium)
          .backgroundColor(this.loading ? '#CCCCCC' : '#007AFF')
          .enabled(!this.loading)
          .onClick(() => {
            if (this.isRegister) {
              this.handleRegister();
            } else {
              this.handleLogin();
            }
          })
          .margin({ bottom: 15 })

        // 切换登录/注册
        Row() {
          Text(this.isRegister ? '已有账号？' : '还没有账号？')
            .fontSize(14)
            .fontColor('#666666')

          Text(this.isRegister ? '去登录' : '去注册')
            .fontSize(14)
            .fontColor('#007AFF')
            .onClick(() => {
              this.isRegister = !this.isRegister;
              this.errorMessage = '';
              this.phone = '';
            })
        }
        .justifyContent(FlexAlign.Center)
        .margin({ top: 20 })
      }
      .width('100%')
      .padding({ left: 30, right: 30 })
    }
    .width('100%')
    .height('100%')
    .backgroundColor('#FFFFFF')
    .justifyContent(FlexAlign.Center)
  }

  /**
   * 处理登录
   */
  async handleLogin() {
    if (!this.username.trim()) {
      this.errorMessage = '请输入用户名';
      return;
    }
    if (!this.password.trim()) {
      this.errorMessage = '请输入密码';
      return;
    }

    this.loading = true;
    this.errorMessage = '';

    try {
      const request: LoginRequest = {
        username: this.username.trim(),
        password: this.password
      };

      const response = await ApiService.login(request);

      // 保存 Token 和用户信息
      await StorageUtil.saveToken(response.token);
      await StorageUtil.saveUserInfo(JSON.stringify(response.userInfo));

      // 跳转到首页
      router.replaceUrl({
        url: 'pages/Index',
        params: {
          userInfo: response.userInfo
        }
      }).catch((err: Error) => {
        console.error(`Failed to navigate: ${JSON.stringify(err)}`);
      });
    } catch (err: Error) {
      this.errorMessage = err.message || '登录失败，请重试';
      console.error(`Login failed: ${JSON.stringify(err)}`);
    } finally {
      this.loading = false;
    }
  }

  /**
   * 处理注册
   */
  async handleRegister() {
    if (!this.username.trim()) {
      this.errorMessage = '请输入用户名';
      return;
    }
    if (!this.password.trim()) {
      this.errorMessage = '请输入密码';
      return;
    }
    if (!this.phone.trim()) {
      this.errorMessage = '请输入手机号';
      return;
    }

    // 简单的手机号验证
    const phoneRegex = /^1[3-9]\d{9}$/;
    if (!phoneRegex.test(this.phone.trim())) {
      this.errorMessage = '手机号格式不正确';
      return;
    }

    this.loading = true;
    this.errorMessage = '';

    try {
      const request: RegisterRequest = {
        username: this.username.trim(),
        password: this.password,
        phone: this.phone.trim()
      };

      const response = await ApiService.register(request);

      // 保存 Token 和用户信息
      await StorageUtil.saveToken(response.token);
      await StorageUtil.saveUserInfo(JSON.stringify(response.userInfo));

      // 跳转到首页
      router.replaceUrl({
        url: 'pages/Index',
        params: {
          userInfo: response.userInfo
        }
      }).catch((err: Error) => {
        console.error(`Failed to navigate: ${JSON.stringify(err)}`);
      });
    } catch (err: Error) {
      this.errorMessage = err.message || '注册失败，请重试';
      console.error(`Register failed: ${JSON.stringify(err)}`);
    } finally {
      this.loading = false;
    }
  }
}

