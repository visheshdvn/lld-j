package org.cache.evictionPolicy.impl;

import org.cache.controllers.DLLController;
import org.cache.evictionPolicy.EvictionAlgorithm;
import org.cache.storage.impl.cache.DoublyLinkedListNode;

//Note: Eviction policy class interacts with the internal linked-list through
// a controller class. It doesn't initialize the linked-list here so that we can swap
// eviction policies at runtime.
public class LRUEvictionPolicy<K> implements EvictionAlgorithm<K>
{
	private final DLLController<K> dllController;

	public LRUEvictionPolicy(DLLController<K> dllController)
	{
		this.dllController = dllController;
	}

	@Override
	public synchronized void keyAccessed(K key) throws Exception
	{
		if (dllController.containsKey(key)) {
			dllController.moveNodeToFirst(key);
		} else {
//			New key: add it to tail
			dllController.addNewNode(key);
		}
	}

	@Override
	public synchronized K evictKey() throws Exception
	{
		DoublyLinkedListNode<K> node = dllController.getHead();
		if(node == null) {
			return null;
		}

		return dllController.evictHead();
	}
}
