import {User} from '../data/user/user';

export class Channel {
  name: string;
  users: User[];
  creator: User;
  isPublic: boolean;
  messages: Message[];
}

export class Message {
  // TODO
}
