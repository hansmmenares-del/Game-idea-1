package com.hans.errorhandler;
/**
 * <h3>ErrorHandler is the general error manager.</h3>
 * Its main purpose is to help return small or large strings of text
 * that explains the error, where ocurred and how to solve.<p>
 * In order to create methods in this class:
 * - Its needed to spot a possible error.
 * - Create a method in ErrorHandler with a representative name of the error (i.e. 'public static String IAEmethodName_badArgument()'').
 * - Explain the error
 * (i.e. return
 * "IAEgetSprites_description:" +
 * "\n" +
 * "Description can not be null, empty nor white-space." +
 * "In order to set the image need to specify description (String) and position" +
 * "in the method called 'getSprites'";)
 * - call "ErrorHandler."
 * - select the
 * @author Bahgarska
**/
public class ErrorHandler
{
    public static String IAEgetSprite_description()
        {
            return
                "IAEgetSprites_description: getSprite() Error " +
                "\n" +
                "Description can not be null, empty nor white-space." +
                "In order to set the image need to specify description (String) and position" +
                "in the method called 'getSprites'";
        }
}
