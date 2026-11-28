package org.cache.controllers;

import org.cache.storage.impl.cache.DoublyLinkedList;
import org.cache.storage.impl.cache.DoublyLinkedListNode;

import java.util.HashMap;
import java.util.Map;

public class DLLController<K>
{
	private final DoublyLinkedList<K> dll;
	private final Map<K, DoublyLinkedListNode<K>> keyToNodeMap;

	public DLLController()
	{
		this.dll = new DoublyLinkedList<>();

//		Should this be ConcurrentHashMap??
//		ans: not needed because we use a thread based executor therefore,
//		for operations on one key, one thread will only be used. Therefore,
//		no chances of collision.
		this.keyToNodeMap = new HashMap<>();
	}

	public boolean containsKey(K key) {
		return keyToNodeMap.containsKey(key);
	}

	public DoublyLinkedListNode<K> getNodeForKey(K key) {
		return keyToNodeMap.get(key);
	}

	public void addNewNode(K key) {
		DoublyLinkedListNode<K> newNode = new DoublyLinkedListNode<>(key);
		dll.addNodeAtTail(newNode);
		keyToNodeMap.put(key, newNode);
	}

//	we should have
	public void moveNodeToFirst(K key) {
		DoublyLinkedListNode<K> node = keyToNodeMap.get(key);
		dll.detachNode(node);
		dll.addNodeAtTail(node);
	}

	public DoublyLinkedListNode<K> getHead() {
		return dll.getHead();
	}

	public K evictHead() {
		K key = dll.getHead().getValue();
		dll.removeHead();
		keyToNodeMap.remove(key);

		return key;
	}
}
