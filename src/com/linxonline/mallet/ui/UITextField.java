 package com.linxonline.mallet.ui ;

import java.util.List ;

import com.linxonline.mallet.renderer.* ;
import com.linxonline.mallet.input.* ;
import com.linxonline.mallet.event.* ;
import com.linxonline.mallet.maths.* ;

import com.linxonline.mallet.ui.gui.GUIText ;

public class UITextField extends UIElement
{
	private final EventQueue<Boolean> DISPLAY_SYSTEM_KEYBOARD = Event.get( "DISPLAY_SYSTEM_KEYBOARD" ) ;
	private final StringBuilder text = new StringBuilder() ;

	private boolean editing = false ;
	private int cursorIndex = 0 ;

	public final static Connect.Signal cursorIndexChanged = new Connect.Signal() ;
	public final static Connect.Signal textChanged = new Connect.Signal() ;
	public final static Connect.Signal submitChanged = new Connect.Signal() ;
	public final static Connect.Signal editChanged = new Connect.Signal() ;

	public UITextField()
	{
		super() ;
		UIElement.connect( this, elementEngaged, ( final UITextField _this ) ->
		{
			DISPLAY_SYSTEM_KEYBOARD.add( true ) ;
		} ) ;

		UIElement.connect( this, elementDisengaged, ( final UITextField _this ) ->
		{
			if( editing != false )
			{
				editing = false ;
				UIElement.signal( UITextField.this, editChanged ) ;
			}
			DISPLAY_SYSTEM_KEYBOARD.add( false ) ;
		} ) ;

		setMouseReleasedAction( ( final UIElement.Component _listener, final InputEvent _event ) ->
		{
			if( editing != true )
			{
				editing = true ;
				UIElement.signal( UITextField.this, editChanged ) ;
			}
			return _listener.mouseReleased( _event ) ;
		} ) ;

		setKeyPressedAction( ( final UIElement.Component _listener, final InputEvent _event ) ->
		{
			switch( _event.getKeyCode() )
			{
				case ENTER :
				{
					UIElement.signal( UITextField.this, submitChanged ) ;
					return InputEvent.Action.CONSUME ;
				}
			}

			return _listener.keyPressed( _event ) ;
		} ) ;
	}

	/**
		A UITextField is only considered unengaged once a mouse-click
		or touch even is activated outside of its area.
	*/
	@Override
	public boolean continueEngagement( final InputEvent _input )
	{
		switch( _input.getInputType() )
		{
			default             : return true ;
			case MOUSE1_PRESSED : return isIntersectInput( _input ) ;
			case TOUCH_DOWN     : return isIntersectInput( _input ) ;
		}
	}

	public final void setCursorIndex( final int _index )
	{
		if( cursorIndex != _index )
		{
			cursorIndex = _index ;
			UIElement.signal( this, cursorIndexChanged ) ;
		}
	}

	public final int getCursorIndex()
	{
		return cursorIndex ;
	}

	public boolean isEditing()
	{
		return editing ;
	}

	public final StringBuilder getText()
	{
		return text ;
	}

	public static class Meta extends UIElement.Meta
	{
		public Meta()
		{
			super() ;
		}

		@Override
		public String getElementType()
		{
			return "UITEXTFIELD" ;
		}
	}
}
