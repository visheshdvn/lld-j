package org.cache.evictionPolicy.impl;

import org.cache.evictionPolicy.EvictionAlgorithm;
import org.cache.storage.impl.cache.DoublyLinkedList;
import org.cache.storage.impl.cache.DoublyLinkedListNode;

import java.util.HashMap;
import java.util.Map;

public class LRUEvictionPolicy<K> implements EvictionAlgorithm<K>
{
	private final DoublyLinkedList<K> dll;
	private final Map<K, DoublyLinkedListNode<K>> keyToNodeMap;

	public LRUEvictionPolicy() {
		this.dll = new DoublyLinkedList<>();

//		Should this be ConcurrentHashMap??
//		ans: not needed because we use a thread based executor therefore,
//		for operations on one key, one thread will only be used. Therefore,
//		no chances of collision.
		this.keyToNodeMap = new HashMap<>();
	}

	@Override
	public synchronized void keyAccessed(K key) throws Exception
	{
		if (keyToNodeMap.containsKey(key)) {
			DoublyLinkedListNode<K> node = keyToNodeMap.get(key);
			dll.detachNode(node);
			dll.addNodeAtTail(node);
		} else {
//			New key: add it to tail
			DoublyLinkedListNode<K> newNode = new DoublyLinkedListNode<>(key);
			dll.addNodeAtTail(newNode);
			keyToNodeMap.put(key, newNode);
		}
	}

	@Override
	public synchronized K evictKey() throws Exception
	{
		DoublyLinkedListNode<K> node = dll.getHead();
		if(node == null) {
			return null;
		}

		K key = node.getValue();
		dll.removeHead();
		keyToNodeMap.remove(key);

		return key;
	}
}
