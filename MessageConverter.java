
public class MessageConverter {

    public String convertMessage(String file, String type) {
        IMessageConvert obj = MessageFactory.getObj(type);
        String result = obj.convert(file);
        return result;
    }
}
