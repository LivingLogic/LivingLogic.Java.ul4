/*
** Copyright 2026 by LivingLogic AG, Bayreuth/Germany
** All Rights Reserved
** See LICENSE for the license
*/

package com.livinglogic.ul4;

public class FunctionSuper extends Function
{
	@Override
	public String getNameUL4()
	{
		return "super";
	}

	private static final Signature signature = new Signature().addPositionalOnly("obj");

	@Override
	public Signature getSignature()
	{
		return signature;
	}

	@Override
	public Object evaluate(EvaluationContext context, BoundArguments args)
	{
		return call(context, args.get(0));
	}

	/**
	<p>Return the view of {@code obj} for the template that is currently
	executing (see {@link UL4Super}).</p>
	**/
	public static Object call(EvaluationContext context, Object obj)
	{
		if (!(obj instanceof UL4Super))
			throw new ArgumentTypeMismatchException("super({!t}) not supported", obj);

		Template template = context.getTemplate();
		if (template != null)
		{
			Template parentTemplate;
			while ((parentTemplate = template.getParentTemplate()) != null)
				template = parentTemplate;
		}
		return ((UL4Super)obj).superUL4(context, template);
	}

	public static final Function function = new FunctionSuper();
}
