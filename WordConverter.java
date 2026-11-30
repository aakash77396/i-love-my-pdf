public class WordConverter implements IMessageConvert {
    public String convert(String file){
        return "<word> " + file + " </word>";
    }

}
