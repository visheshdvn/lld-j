package org.cache.storage.impl.cache;

public class DoublyLinkedListNode<K>
{
	private final K value;
	DoublyLinkedListNode<K> next;
	DoublyLinkedListNode<K> prev;

	public DoublyLinkedListNode(K value)
	{
		this.value = value;
	}

	public K getValue()
	{
		return this.value;
	}
}
