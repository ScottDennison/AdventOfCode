package uk.co.scottdennison.java.libs.text.input;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public final class LineReader {
	public static enum BooleanGridShape {
		JAGGED,
		RECTANGLE,
		SQUARE
	};

	private interface Processor<T> {
		T process(char[] chars, int offset, int count);
	}

	private interface TrimmableProcessor<T> extends Processor<T> {
		boolean isEmpty(T t);
	}

	private static class StringProcessor implements TrimmableProcessor<String> {
		public static final StringProcessor INSTANCE = new StringProcessor();

		private StringProcessor() {
		}

		@Override
		public String process(char[] chars, int offset, int count) {
			return new String(chars, offset, count);
		}

		@Override
		public boolean isEmpty(String s) {
			return s.isEmpty();
		}
	}

	private static class CharArrayProcessor implements TrimmableProcessor<char[]> {
		public static final CharArrayProcessor INSTANCE = new CharArrayProcessor();

		private CharArrayProcessor() {
		}

		@Override
		public char[] process(char[] chars, int offset, int count) {
			char[] charsSelection = new char[count];
			System.arraycopy(chars, offset, charsSelection, 0, count);
			return charsSelection;
		}

		@Override
		public boolean isEmpty(char[] chars) {
			return chars.length < 1;
		}
	}

	private static class BooleanGridProcessor implements TrimmableProcessor<boolean[]> {
		private static final int NO_2D_REQUIRED = -2;
		private static final int NO_WIDTH_YET = -1;

		private final char trueChar;
		private final char falseChar;
		private int width;

        private BooleanGridProcessor(char trueChar, char falseChar, boolean require2D) {
            this.trueChar = trueChar;
            this.falseChar = falseChar;
			this.width = require2D ? NO_WIDTH_YET : NO_2D_REQUIRED;
        }

        @Override
		public boolean[] process(char[] chars, int offset, int count) {
			switch (width) {
				case NO_2D_REQUIRED:
					break;
				case NO_WIDTH_YET:
					width = count;
					break;
                default:
					if (count != width) {
						throw new IllegalStateException("Not 2D");
					}
			}
			boolean[] result = new boolean[count];
			for (int resultIndex=0, charsIndex=offset; resultIndex<count; resultIndex++, charsIndex++) {
				char chr = chars[charsIndex];
				boolean bool;
				if (chr == trueChar) {
					bool = true;
				}
				else if (chr == falseChar) {
					bool = false;
				}
				else {
					throw new IllegalStateException("Unexpected character");
				}
				result[resultIndex] = bool;
			}
			return result;
		}

		@Override
		public boolean isEmpty(boolean[] result) {
			return result.length < 1;
		}
	}

	private static class RegexProcessor implements Processor<Matcher> {
		private final Pattern pattern;

		private RegexProcessor(Pattern pattern) {
			this.pattern = pattern;
		}

		@Override
		public Matcher process(char[] chars, int offset, int count) {
			Matcher matcher = pattern.matcher(new String(chars, offset, count));
			if (!matcher.matches()) {
				throw new IllegalStateException("Could not parse line");
			}
			return matcher;
		}
	}

	private final char[] chars;

	private LineReader(char[] chars) {
		this.chars = chars;
	}

	public static LineReader create(char[] chars) {
		int length = chars.length;
		char[] charsCopy = new char[length];
		System.arraycopy(chars, 0, charsCopy, 0, length);
		return new LineReader(charsCopy);
	}

	public static LineReader createWithoutCopy(char[] chars) {
		return new LineReader(chars);
	}

	private static class Iterator<T> implements java.util.Iterator<T> {
		private final Processor<T> processor;
		private final char[] chars;
		private int index = 0;
		private boolean hasNextLine;
		private T next;

		private Iterator(char[] chars, Processor<T> processor) {
			this.processor = processor;
			this.chars = chars;
			this.update();
		}

		@Override
		public boolean hasNext() {
			return this.hasNextLine;
		}

		@Override
		public T next() {
			if (this.hasNextLine) {
				T value = this.next;
				this.update();
				return value;
			}
			else {
				throw new NoSuchElementException("No more lines.");
			}
		}

		private void update() {
			char[] chars = this.chars;
			int charCount = this.chars.length;
			int startIndex = this.index;
			if (startIndex >= charCount) {
				this.hasNextLine = false;
			}
			else {
				int stopIndex = startIndex;
				int nextStartIndex = charCount;
				while (stopIndex < charCount) {
					boolean shouldStop = false;
					switch (chars[stopIndex]) {
						case '\n':
							shouldStop = true;
							nextStartIndex = stopIndex + 1;
							break;
						case '\r':
							shouldStop = true;
							int potentialCRIndex = stopIndex + 1;
							if (potentialCRIndex < charCount && chars[potentialCRIndex] == '\n') {
								nextStartIndex = potentialCRIndex + 1;
							}
							else {
								nextStartIndex = potentialCRIndex;
							}
							break;
						default:
							// Continue the loop.
					}
					if (shouldStop) {
						break;
					}
					stopIndex++;
				}
				this.index = nextStartIndex;
				this.next = this.processor.process(chars, startIndex, stopIndex - startIndex);
				this.hasNextLine = true;
			}
		}
	}

	public java.util.Iterator<String> stringsIterator() {
		return this.iterator(StringProcessor.INSTANCE);
	}

	public java.util.Iterator<char[]> charArraysIterator() {
		return this.iterator(CharArrayProcessor.INSTANCE);
	}

	public java.util.Iterator<Matcher> regexIterator(Pattern pattern) {
		return this.iterator(new RegexProcessor(pattern));
	}

	private <T> Iterator<T> iterator(Processor<T> processor) {
		return new Iterator<>(this.chars, processor);
	}

	public List<String> stringsList(boolean trimEmpty) {
		return this.list(StringProcessor.INSTANCE, trimEmpty);
	}

	public List<char[]> charArraysList(boolean trimEmpty) {
		return this.list(CharArrayProcessor.INSTANCE, trimEmpty);
	}

	public String[] stringsArray(boolean trimEmpty) {
		return this.stringsList(trimEmpty).toArray(new String[0]);
	}

	public char[][] charArraysArray(boolean trimEmpty) {
		return this.charArraysList(trimEmpty).toArray(new char[0][]);
	}

	private <T> List<T> list(TrimmableProcessor<T> processor, boolean trimEmpty) {
		Iterator<T> iterator = this.iterator(processor);
		List<T> items = new ArrayList<>();
		while (iterator.hasNext()) {
			items.add(iterator.next());
		}
		if (trimEmpty) {
			int itemsToRemove = 0;
			for (int index = items.size() - 1; index >= 0 && processor.isEmpty(items.get(index)); index++) {
				itemsToRemove++;
			}
			if (itemsToRemove > 0) {
				items = new ArrayList<>(items.subList(0, items.size() - itemsToRemove));
			}
		}
		return items;
	}

	public Iterable<String> strings() {
		return LineReader.this::stringsIterator;
	}

	public Iterable<char[]> charArrays() {
		return LineReader.this::charArraysIterator;
	}

	public Iterable<Matcher> regexes(Pattern pattern) {
		return () -> this.regexIterator(pattern);
	}

	public Stream<String> stringsStream() {
		return stream(this.stringsIterator());
	}

	public Stream<char[]> charArraysStream() {
		return stream(this.charArraysIterator());
	}

	public Stream<Matcher> regexesStream(Pattern pattern) {
		return stream(this.regexIterator(pattern));
	}

	private static <T> Stream<T> stream(java.util.Iterator<T> iterator) {
		return StreamSupport.stream(Spliterators.spliteratorUnknownSize(iterator, Spliterator.ORDERED), false);
	}

	public static java.util.Iterator<String> stringsIterator(char[] chars) {
		return LineReader.create(chars).stringsIterator();
	}

	public static java.util.Iterator<char[]> charArraysIterator(char[] chars) {
		return LineReader.create(chars).charArraysIterator();
	}

	public static java.util.Iterator<Matcher> regexesIterator(char[] chars, Pattern pattern) {
		return LineReader.create(chars).regexIterator(pattern);
	}

	public static List<String> stringsList(char[] chars, boolean trimEmpty) {
		return LineReader.createWithoutCopy(chars).stringsList(trimEmpty);
	}

	public static List<char[]> charArraysList(char[] chars, boolean trimEmpty) {
		return LineReader.createWithoutCopy(chars).charArraysList(trimEmpty);
	}

	public static String[] stringsArray(char[] chars, boolean trimEmpty) {
		return LineReader.createWithoutCopy(chars).stringsArray(trimEmpty);
	}

	public static char[][] charArraysArray(char[] chars, boolean trimEmpty) {
		return LineReader.createWithoutCopy(chars).charArraysArray(trimEmpty);
	}

	public static Iterable<String> strings(char[] chars) {
		return LineReader.create(chars).strings();
	}

	public static Iterable<char[]> charArrays(char[] chars) {
		return LineReader.create(chars).charArrays();
	}

	public static Iterable<Matcher> regexes(char[] chars, Pattern pattern) {
		return LineReader.create(chars).regexes(pattern);
	}

	public static Stream<String> stringsStream(char[] chars) {
		return LineReader.create(chars).stringsStream();
	}

	public static Stream<char[]> charArraysStream(char[] chars) {
		return LineReader.create(chars).charArraysStream();
	}

	public static Stream<Matcher> regexesStream(char[] chars, Pattern pattern) {
		return LineReader.create(chars).regexesStream(pattern);
	}

	public static boolean[][] booleanGrid(char[] chars, char trueChar, char falseChar, BooleanGridShape shape) {
		boolean[][] result = LineReader.createWithoutCopy(chars).list(new BooleanGridProcessor(trueChar, falseChar, shape != BooleanGridShape.JAGGED), true).toArray(new boolean[0][]);
		if (shape == BooleanGridShape.SQUARE && result.length != result[0].length) {
			throw new IllegalStateException("Non-square grid.");
		}
		return result;
	}
}
