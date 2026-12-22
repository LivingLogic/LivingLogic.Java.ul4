/*
** Copyright 2026 by LivingLogic AG, Bayreuth/Germany
** All Rights Reserved
** See LICENSE for the license
*/

package com.livinglogic.ul4;

/**
<p>Implementing this interface makes an object usable as the argument of the
UL4 function {@code super}.</p>

<p>UL4 itself doesn't know how an object finds the templates that are
available as its attributes. An object that searches for them in several
places (so that a template found in one place overrides a template with the
same name in a later place) can implement this interface, to give the
overriding template access to the overridden one: In a template
{@code super(obj)} returns what {@link #superUL4} returns for {@code obj},
which should be a view of {@code obj} whose attributes are only searched in
the places that come after the place where the calling template has been
found.</p>
**/
public interface UL4Super
{
	/**
	<p>Return the view of this object for the template {@code template}.</p>

	@param context The evaluation context.
	@param template The template that called {@code super}. For a call from
	                a nested template this is the outermost template.
	@return The object that {@code super} should return.
	**/
	Object superUL4(EvaluationContext context, Template template);
}
