import {NgModule} from '@angular/core';
import {RouterModule, Routes} from '@angular/router';
import {WelcomeComponent} from './welcome/welcome.component';
import {LoginComponent} from './login/login.component';
import {AuthGuardService} from './authentication/auth-guard.service';
import {ManageUserComponent} from './manage-user/manage-user.component';
import {AccessDeniedComponent} from './error/access-denied/access-denied.component';
import {NotFoundComponent} from './error/not-found/not-found.component';
import {ChannelListComponent} from './channel/channel-list/channel-list.component';
import {ChatComponent} from './chat/chat.component';
import {TagsComponent} from './tags/tags.component';
import {SuperChannelComponent} from './channel/super-channel/super-channel.component';
import {SettingsComponent} from './user/settings/settings.component';
import {InvitationsComponent} from './invitations/invitations.component';
import {ResetPasswordComponent} from './reset-password/reset-password.component';
import {LogComponent} from './log/log.component';

/**
 * Routes of application
 */
const routes: Routes = [
  {path: '', component: WelcomeComponent, canActivate: [AuthGuardService]},
  {path: 'welcome', component: WelcomeComponent, canActivate: [AuthGuardService]},
  {path: 'settings', component: SettingsComponent, canActivate: [AuthGuardService]},
  {path: 'manage-user', component: ManageUserComponent, canActivate: [AuthGuardService], data: {allowedRoles: ['ADMIN']}},
  {path: 'channels', component: ChannelListComponent, canActivate: [AuthGuardService]},
  {path: 'chat/:id', component: ChatComponent, canActivate: [AuthGuardService]},
  {path: 'tags', component: TagsComponent},
  {path: 'channel/:id', component: SuperChannelComponent, canActivate: [AuthGuardService]},
  {path: 'invitations', component: InvitationsComponent, canActivate: [AuthGuardService]},
  {path: 'password-reset/:token', component: ResetPasswordComponent},
  {path: 'password-reset', component: ResetPasswordComponent},
  {path: 'login', component: LoginComponent},
  {path: 'access-denied', component: AccessDeniedComponent},
  {path: 'system-log', component: LogComponent},
  {path: 'not-found', component: NotFoundComponent},
  {path: '**', redirectTo: 'not-found'}  // all paths which are not defined redirect to not found page
];

/**
 * Defines all navigation routes of application
 */
@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
