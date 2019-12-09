import {User} from '../data/user/user';

export class Channel {
  id: number;
  name: string;
  users: User[];
  moderators: User[];
  invited: User[];
  creator: User;
  isPublic: boolean;
  messages: string[];
}

export class Message {
  id: number;
  text: string;
  timestamp: string;
  creator: User;
}



