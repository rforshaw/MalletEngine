package com.linxonline.mallet.input ;

public final class InputEvent
{
	private final static int BLANK = 0 ;
	private final static int ACTION_KEY = 1 << 0 ;
	private final static int CONSUMED = 1 << 1 ;

	private int flags = BLANK ;

	public InputID id = InputID.NONE ;
	public InputType inputType = InputType.NONE ;

	public KeyCode keycode = KeyCode.NONE ;
	public int mouseX = 0 ;
	public int mouseY = 0 ;

	public long when = 0L ;

	public InputEvent() {}

	public InputEvent( final InputEvent _from )
	{
		super() ;

		flags = _from.flags ;

		id = _from.id ;
		inputType = _from.inputType ;

		keycode = _from.keycode ;
		mouseX = _from.mouseX ;
		mouseY = _from.mouseY ;

		when = _from.when ;
	}

	public void setID( final InputID _id )
	{
		id = _id ;
	}

	public void setInput( final InputType _type, final int _x, final int _y )
	{
		setInput( _type, _x, _y, when ) ;
	}

	public void setInput( final InputType _type, final int _x, final int _y, final long _when )
	{
		inputType = _type ;
		mouseX = _x ;
		mouseY = _y ;
		when = _when ;
		flags = BLANK ;
	}

	public void setInput( final InputType _type, final KeyCode _keycode, final long _when )
	{
		inputType = _type ;
		keycode = _keycode ;
		when = _when ;
		flags = BLANK ;
	}

	public InputID getID()
	{
		return id ;
	}

	public InputType getInputType()
	{
		return inputType ;
	}

	public KeyCode getKeyCode()
	{
		return keycode ;
	}

	public char getKeyCharacter()
	{
		return keycode.character ;
	}

	public void consume()
	{
		flags = flags | CONSUMED ;
	}

	/**
		If true the input event should no longer
		be processed.
	*/
	public boolean isConsumed()
	{
		return ( flags & CONSUMED ) == CONSUMED ;
	}

	public boolean isActionKey()
	{
		return ( flags & ACTION_KEY ) == ACTION_KEY ;
	}

	public int getMouseX()
	{
		return mouseX ;
	}

	public int getMouseY()
	{
		return mouseY ;
	}

	public long getWhen()
	{
		return when ;
	}

	public String toString()
	{
		final StringBuffer buffer = new StringBuffer() ;
		buffer.append( '[' ) ;
		buffer.append( inputType ) ;
		switch( inputType )
		{
			case KEYBOARD_RELEASED :
			case KEYBOARD_PRESSED  :
			{
				buffer.append( " KeyCode: " + keycode ) ;
				break ;
			}
			default :
			{
				buffer.append( " X: " + mouseX ) ;
				buffer.append( " Y: " + mouseY ) ;
				break ;
			}
		}
		buffer.append( ']' ) ;
		return buffer.toString() ;
	}

	public enum Action
	{
		PROPAGATE,			// Continue passing the InputEvent to the next IInputHandler
		CONSUME				// Do not propagate the InputEvent any further
	}
}
