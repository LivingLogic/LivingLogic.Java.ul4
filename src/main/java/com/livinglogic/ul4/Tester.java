/*
** Copyright 2009-2025 by LivingLogic AG, Bayreuth/Germany
** All Rights Reserved
** See LICENSE for the license
*/

package com.livinglogic.ul4;

import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.io.IOException;
import java.io.UnsupportedEncodingException;

import org.antlr.runtime.RecognitionException;

import com.livinglogic.ul4on.Encoder;
import com.livinglogic.ul4on.Decoder;
import com.livinglogic.ul4on.UL4ONSerializable;

import static com.livinglogic.ul4on.Utils.loads;
import static com.livinglogic.ul4on.Utils.dumps;

public class Tester
{
	/**
	<p>An object that searches for its templates in a list of templates (the
	first template with the requested name wins), and whose view for
	{@code super} only searches behind the template that called {@code super}.</p>

	<p>This is the Java version of the class {@code ObjectWithSuper} in the
	Python UL4 tests ({@code test/test_ul4.py} in XIST), which pass such an
	object as an UL4ON dump.</p>
	**/
	public static class ObjectWithSuper implements UL4GetAttr, UL4Super, UL4ONSerializable
	{
		public static final String UL4ONNAME = "de.livinglogic.ul4.test.objectwithsuper";

		private ObjectWithSuper self;
		private List<Template> templates;
		private int start;

		public ObjectWithSuper()
		{
			this.self = this;
			this.templates = List.of();
			this.start = 0;
		}

		private ObjectWithSuper(ObjectWithSuper self, int start)
		{
			this.self = self;
			this.templates = self.templates;
			this.start = start;
		}

		@Override
		public Object getAttrUL4(EvaluationContext context, String key)
		{
			if (key.startsWith("t_"))
			{
				String name = key.substring(2);
				for (int i = start; i < templates.size(); ++i)
				{
					Template template = templates.get(i);
					if (name.equals(template.getNameUL4()))
						return new BoundTemplate(self, template);
				}
			}
			return new UndefinedAttribute(this, key);
		}

		@Override
		public Object superUL4(EvaluationContext context, Template template)
		{
			return new ObjectWithSuper(self, templates.indexOf(template) + 1);
		}

		@Override
		public String getUL4ONName()
		{
			return UL4ONNAME;
		}

		@Override
		public void dumpUL4ON(Encoder encoder) throws IOException
		{
			encoder.dump(templates);
		}

		@Override
		@SuppressWarnings("unchecked")
		public void loadUL4ON(Decoder decoder) throws IOException
		{
			templates = (List<Template>)decoder.load();
		}
	}

	public static String readStdIn() throws IOException, UnsupportedEncodingException
	{
		StringBuilder buffer = new StringBuilder();

		java.io.InputStreamReader reader = new java.io.InputStreamReader(System.in, "utf-8");

		for (;;)
		{
			int c = reader.read();

			if (c == -1)
				break;
			buffer.append((char)c);
		}
		return buffer.toString();
	}

	public static Template compileTemplate(String source, String name, Template.Whitespace whitespace, String signature)
	{
		return new Template(source, name, "test", whitespace, signature);
	}

	public static String executeCommand(Map<String, Object> data)
	{
		String command = (String)data.get("command");
		Object templateString = data.get("template");
		Template template = null;

		if (templateString instanceof String)
			template = compileTemplate((String)templateString, (String)data.get("name"), Template.Whitespace.fromString((String)data.get("whitespace")), (String)data.get("signature"));
		else
			template = (Template)templateString;

		Map<String, Object> globalVariables = (Map<String, Object>)data.get("globalvariables");
		Map<String, Object> variables = (Map<String, Object>)data.get("variables");
		Integer milliSecondsObj = (Integer)data.get("milliseconds");
		int milliSeconds = milliSecondsObj != null ? ((int)milliSecondsObj) : -1;

		String output;

		if (command.equals("render"))
		{
			java.io.Writer writer = new java.io.StringWriter();
			template.render(writer, milliSeconds, globalVariables, variables);
			output = writer.toString();
		}
		else if (command.equals("renders"))
		{
			output = template.renders(milliSeconds, globalVariables, variables);
		}
		else if (command.equals("call"))
		{
			Object outputObject = template.call(milliSeconds, globalVariables, variables);
			output = com.livinglogic.ul4on.Utils.dumps(outputObject);
		}
		else
			throw new RuntimeException("unknown command " + FunctionRepr.call(command));
		return output;
	}

	@SuppressWarnings("unchecked")
	public static void main(String[] args) throws IOException, UnsupportedEncodingException
	{
		Template.register4UL4ON();
		com.livinglogic.ul4on.Utils.register(ObjectWithSuper.UL4ONNAME, id -> new ObjectWithSuper());

		Map<String, Object> data = (Map<String, Object>)loads(readStdIn(), null);

		String output = executeCommand(data);

		// We can't use {@code System.out.print} here
		// because this gives us no control over the encoding.
		// We also can't use {@code System.out.write} with UTF-8 bytes
		// because this won't work reliably when running under Gradle.
		// For example if we output a single CR (i.e. "\r")
		// this will get swallowed by Gradle.
		byte[] outputBytes = output.getBytes("utf-8");
		System.out.println("hexdump:" + HexFormat.of().formatHex(outputBytes));
	}
}
