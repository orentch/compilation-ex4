import java.io.*;
import java.io.PrintWriter;
import java_cup.runtime.Symbol;
import ast.*;
import ir.*;
import dfa.*;
import java.util.TreeSet;

public class Main
{
	static public void main(String argv[])
	{
		Lexer l;
		Parser p;
		Symbol s;
		AstDecList ast;
		FileReader fileReader;
		PrintWriter fileWriter;
		String inputFileName = argv[0];
		String outputFileName = argv[1];

		try
		{
			/********************************/
			/* [1] Initialize a file reader */
			/********************************/
			fileReader = new FileReader(inputFileName);

			/********************************/
			/* [2] Initialize a file writer */
			/********************************/
			fileWriter = new PrintWriter(outputFileName);

			/******************************/
			/* [3] Initialize a new lexer */
			/******************************/
			l = new Lexer(fileReader);

			/*******************************/
			/* [4] Initialize a new parser */
			/*******************************/
			p = new Parser(l);

			/***********************************/
			/* [5] 3 ... 2 ... 1 ... Parse !!! */
			/***********************************/
			ast = (AstDecList) p.parse().value;

			/*************************/
			/* [6] Print the AST ... */
			/*************************/
			ast.printMe();

			/**************************/
			/* [7] Semant the AST ... */
			/**************************/
			ast.semantMe();

			/**********************/
			/* [8] IR the AST ... */
			/**********************/
			ast.irMe();

			/**********************/
			/* [8.5] Print IR */
			/**********************/
			Ir.getInstance().printMe();

			DfaUseBeforeSet analysis = new DfaUseBeforeSet();
			// Run the modular DFA engine, then format its collected diagnostics.
			new DfaEngine().run(Ir.getInstance(), analysis);
			if (analysis.getErrors().isEmpty())
			{
				fileWriter.println("!OK");
			}
			else
			{
				for (String name : new TreeSet<String>(analysis.getErrors()))
				{
					fileWriter.println(name);
				}
			}

			/**************************/
			/* [9] Close output file */
			/**************************/
			fileWriter.close();

			/*************************************/
			/* [10] Finalize AST GRAPHIZ DOT file */
			/*************************************/
			AstGraphviz.getInstance().finalizeFile();
		}

		catch (Exception e)
		{
			try
			{
				PrintWriter errorWriter = new PrintWriter(argv[1]);
				String message = e.getMessage();
				if (message != null && message.startsWith("ERROR"))
				{
					errorWriter.println(message);
				}
				else
				{
					errorWriter.println("ERROR");
				}
				errorWriter.close();
			}
			catch (Exception ignored)
			{
			}
		}
	}
}


