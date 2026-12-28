package com.linxonline.mallet.ecs ;

import java.util.List ;

import com.linxonline.mallet.util.MalletList ;
import com.linxonline.mallet.util.BufferedList ;

import com.linxonline.mallet.renderer.* ;
import com.linxonline.mallet.ui.* ;
import com.linxonline.mallet.input.* ;

public class ECSUI implements IECS<ECSUI.Component>
{
	private final BufferedList<Runnable> executions = new BufferedList<Runnable>() ;

	private final List<Component> components = MalletList.<Component>newList() ;
	private final InputState state ;

	private static boolean ctrl = false ;	// This is horrible.

	public ECSUI( final InputState _input )
	{
		state = _input ;
	}

	@Override
	public Component create( final ECSEntity _parent )
	{
		return create( _parent, WorldAssist.getDefault(), CameraAssist.getDefault() ) ;
	}

	public Component create( final ECSEntity _parent, final World _world, final Camera _camera )
	{
		final Component component = new Component( _parent, _world, _camera ) ;
		invokeLater( () ->
		{
			state.addInputHandler( component ) ;
			components.add( component ) ;
		} ) ;
		return component ;
	}

	@Override
	public void remove( final Component _component )
	{
		invokeLater( () ->
		{
			state.removeInputHandler( _component ) ;

			for( final UIElement element : _component.elements )
			{
				element.shutdown() ;
				element.clear() ;
			}
			_component.elements.clear() ;

			components.remove( _component ) ;
		} ) ;
	}

	@Override
	public void update( final double _dt )
	{
		updateExecutions() ;

		final float dt = ( float )_dt ;
		
		final int size = components.size() ;
		for( int i = 0; i < size; ++i )
		{
			components.get( i ).update( dt ) ;
		}
	}

	public boolean isEmpty()
	{
		return components.isEmpty() ;
	}

	private void invokeLater( final Runnable _run )
	{
		if( _run != null )
		{
			executions.add( _run ) ;
		}
	}

	private void updateExecutions()
	{
		executions.update() ;
		final List<Runnable> runnables = executions.getCurrentData() ;
		if( runnables.isEmpty() )
		{
			return ;
		}

		final int size = runnables.size() ;
		for( int i = 0; i < size; i++ )
		{
			runnables.get( i ).run() ;
		}
		runnables.clear() ;
	}

	public static InputEvent.Action processInput( final InputEvent _event, final List<UIElement> _elements )
	{
		// We'll manage the global undo/redo here.
		// This should probably be moved into a proper central location.
		switch( _event.getInputType() )
		{
			default               : break ;
			case KEYBOARD_PRESSED :
			{
				switch( _event.getKeyCode() )
				{
					default   :
					{
						if( ctrl == false )
						{
							break ;
						}

						switch( _event.getKeyCharacter() )
						{
							default  : break ;
							case 'Y' :
								UI.redo() ;
								return InputEvent.Action.CONSUME ;
							case 'Z' :
								UI.undo() ;
								return InputEvent.Action.CONSUME ;
						}
						break ;
					}
					case CTRL : ctrl = true ; break ;
				}
				break ;
			}
			case KEYBOARD_RELEASED :
			{
				switch( _event.getKeyCode() )
				{
					default   : break ;
					case CTRL : ctrl = false ; break ;
				}
				break ;
			}
		}

		final int size = _elements.size() ;
		for( int i = 0; i < size; i++ )
		{
			final UIElement element = _elements.get( i ) ;
			if( element.passInputEvent( _event ) == InputEvent.Action.CONSUME )
			{
				return InputEvent.Action.CONSUME ;
			}
		}

		return InputEvent.Action.PROPAGATE ;
	}

	public class Component extends ECSEntity.Component implements IInputHandler
	{
		private final List<UIElement> elements = MalletList.<UIElement>newList() ;
		private final World world ;
		private final Camera camera ;

		private boolean enable = true ;
		private boolean ctrl = false ;

		private Component
		(
			final ECSEntity _parent,
			final World _world,
			final Camera _camera
		)
		{
			_parent.super() ;
			world = _world ;
			camera = _camera ;
		}

		public void enable()
		{
			enable = true ;
		}

		public void disable()
		{
			enable = false ;
		}

		@Override
		public InputEvent.Action passInputEvent( final InputEvent _event )
		{
			if( enable == false )
			{
				return InputEvent.Action.PROPAGATE ;
			}

			return processInput( _event, elements ) ;
		}

		/**
			Add _element to UIComponent using the elements 
			layer to determine order.
			An element with a higher layer will be updated 
			first, for example an element with layer 100 
			will be processed first compared to an element 
			with a layer of 10.
		*/
		public <T extends UIElement> T addElement( final T _element )
		{
			final int layer = _element.getLayer() ;
			final int size = elements.size() ;
			for( int i = 0; i < size; i++ )
			{
				if( layer >= elements.get( i ).getLayer() )
				{
					return addElement( i, _element ) ;
				}
			}

			return addElement( elements.size(), _element ) ;
		}

		private <T extends UIElement> T addElement( final int _index, final T _element )
		{
			if( elements.contains( _element ) == false )
			{
				elements.add( _index, _element ) ;
				_element.setWorldAndCamera( getWorld(), getCamera() ) ;
			}
			return _element ;
		}

		/**
			Removing an element will shut it down.
			Removing any assigned resources and blanking 
			it out.
		*/
		public void removeElement( final UIElement _element )
		{
			ECSUI.this.invokeLater( () ->
			{
				if( elements.remove( _element ) )
				{
					_element.shutdown() ;
					_element.clear() ;
				}
			} ) ;
		}

		public World getWorld()
		{
			return world ;
		}

		public Camera getCamera()
		{
			return camera ;
		}

		private void update( final float _dt )
		{
			if( elements.isEmpty() )
			{
				return ;
			}

			final int size = elements.size() ;
			for( int i = 0; i < size; i++ )
			{
				final UIElement element = elements.get( i ) ;
				element.update( _dt ) ;
				if( element.destroy )
				{
					removeElement( element ) ;
				}
			}
		}
	}
}
