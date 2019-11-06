import {User} from '../data/user/user';

export class Channel {
  name: string;
  users: User[];
  creator: User;
  messages: Message[];
}

export class Message {
  sender: User;
  content: MessageContent;
  timestamp: number;
}

abstract class MessageContent {
}

class TextMessage implements MessageContent {
  text: string;
}
