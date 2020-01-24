import {BrowserModule} from '@angular/platform-browser';
import {NgModule} from '@angular/core';
import {AppComponent} from './app.component';
import {GraphQLModule} from './graphql.module';
import {HTTP_INTERCEPTORS, HttpClientModule} from '@angular/common/http';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {AppRoutingModule} from './app-routing.module';
import {WelcomeComponent} from './welcome/welcome.component';
import {LoginComponent} from './login/login.component';
import {TokenInterceptor} from './authentication/token-interseptor';
import {ManageUserComponent} from './manage-user/manage-user.component';
import {AccessDeniedComponent} from './error/access-denied/access-denied.component';
import {NotFoundComponent} from './error/not-found/not-found.component';
import {ConfirmDialogComponent} from './confirm-dialog/confirm-dialog.component';
import {AuthGuardService} from './authentication/auth-guard.service';
import {AuthService} from './authentication/auth.service';
import {MatDialogModule} from '@angular/material/dialog';
import {MatSnackBarModule} from '@angular/material/snack-bar';
import {ManageUserDialogComponent} from './manage-user/manage-user-dialog/manage-user-dialog.component';
import {MatSlideToggleModule} from '@angular/material/slide-toggle';
import {MatInputModule} from '@angular/material/input';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatButtonModule} from '@angular/material/button';
import {MatCardModule} from '@angular/material/card';
import {MatIconModule} from '@angular/material/icon';
import {MatMenuModule} from '@angular/material/menu';
import {MatRadioModule} from '@angular/material/radio';
import {MatTableModule} from '@angular/material/table';
import {MatToolbarModule} from '@angular/material/toolbar';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {MatSelectModule} from '@angular/material/select';
import {MatPaginatorModule} from '@angular/material/paginator';
import {MatSortModule} from '@angular/material/sort';
import {ChannelListComponent} from './channel/channel-list/channel-list.component';
import {ManageChannelDialogComponent} from './channel/manage-channel-dialog/manage-channel-dialog.component';
import {ChatComponent} from './chat/chat.component';
import {TagsComponent} from './tags/tags.component';
import {SuperChannelComponent} from './channel/super-channel/super-channel.component';
import {MatExpansionModule, MatListModule, MatProgressSpinnerModule, MatRippleModule} from '@angular/material';
import {MaterialFileInputModule, NGX_MAT_FILE_INPUT_CONFIG} from 'ngx-material-file-input';
import {materialFileInputConfig} from './app.config';
import {UserAddDialogComponent} from './channel/super-channel/user-add-dialog/user-add-dialog.component';
import {InvitationsComponent} from './invitations/invitations.component';
import {MenuComponent} from './menu/menu.component';
import {LayoutModule} from '@angular/cdk/layout';
import {MatSidenavModule} from '@angular/material/sidenav';
import {MatAutocompleteModule} from '@angular/material/autocomplete';
import {SettingsComponent} from './user/settings/settings.component';
import {MatTabsModule} from '@angular/material/tabs';
import {LogComponent} from './log/log.component';
import {SubChannelDialogComponent} from './channel/super-channel/sub-channel-dialog/sub-channel-dialog.component';
import {ResetPasswordComponent} from './reset-password/reset-password.component';
import {MatStepperModule} from '@angular/material/stepper';
import {NgxCaptchaModule} from 'ngx-captcha';
import {MatBadgeModule} from '@angular/material/badge';
import {ManageMessageDialogComponent} from './chat/manage-message-dialog/manage-message-dialog.component';
import {MessageTagDialogComponent} from './chat/message-tag-dialog/message-tag-dialog.component';
import {MessageAttachmentDialogComponent} from './chat/message-attachment-dialog/message-attachment-dialog.component';
import {ManageTagDialogComponent} from './tags/manage-tag-dialog/manage-tag-dialog.component';
import {TagAliasDialogComponent} from './tags/tag-alias-dialog/tag-alias-dialog.component';
import {ChannelTreeComponent} from './channel/channel-tree/channel-tree.component';
import {MatTreeModule} from "@angular/material/tree";

@NgModule({
  declarations: [
    AppComponent,
    WelcomeComponent,
    LoginComponent,
    ManageUserComponent,
    AccessDeniedComponent,
    NotFoundComponent,
    ConfirmDialogComponent,
    ManageUserDialogComponent,
    ChannelListComponent,
    ChatComponent,
    TagsComponent,
    ManageChannelDialogComponent,
    SuperChannelComponent,
    MenuComponent,
    SettingsComponent,
    SuperChannelComponent,
    UserAddDialogComponent,
    LogComponent,
    InvitationsComponent,
    SubChannelDialogComponent,
    ResetPasswordComponent,
    ManageMessageDialogComponent,
    MessageTagDialogComponent,
    MessageAttachmentDialogComponent,
    ChannelTreeComponent,
    ManageTagDialogComponent,
    TagAliasDialogComponent,
  ],
    imports: [
        BrowserModule,
        GraphQLModule,
        HttpClientModule,
        BrowserAnimationsModule,
        AppRoutingModule,
        MatCardModule,
        MatFormFieldModule,
        MatToolbarModule,
        MatInputModule,
        MatButtonModule,
        MatTableModule,
        MatIconModule,
        MatMenuModule,
        MatRadioModule,
        MatDialogModule,
        MatSnackBarModule,
        MatSlideToggleModule,
        ReactiveFormsModule,
        MatSelectModule,
        MatPaginatorModule,
        MatSortModule,
        MatProgressSpinnerModule,
        MaterialFileInputModule,
        MatListModule,
        MatRippleModule,
        LayoutModule,
        MatSidenavModule,
        MatExpansionModule,
        MatAutocompleteModule,
        MatTabsModule,
        MatRippleModule,
        MatExpansionModule,
        FormsModule,
        MatStepperModule,
        NgxCaptchaModule,
        MatBadgeModule,
        MatTreeModule,
    ],
  providers: [
    AuthGuardService,
    {
      provide: HTTP_INTERCEPTORS,
      useClass: TokenInterceptor,
      multi: true
    },
    AuthService,
    {
      provide: NGX_MAT_FILE_INPUT_CONFIG,
      useValue: materialFileInputConfig
    }
  ],
  bootstrap: [AppComponent],
  entryComponents: [
    ConfirmDialogComponent,
    ManageUserDialogComponent,
    ManageChannelDialogComponent,
    UserAddDialogComponent,
    SubChannelDialogComponent,
    ManageMessageDialogComponent,
    MessageTagDialogComponent,
    MessageAttachmentDialogComponent,
    ManageTagDialogComponent,
    TagAliasDialogComponent,
  ]
})
export class AppModule {
}
