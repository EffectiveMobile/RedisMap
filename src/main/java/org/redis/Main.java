package org.redis;

public class Main {

	public static void main(String[] args) {

		MyRedis myRedis = new MyRedis("localhost", 6379);

		myRedis.put("key1", "value1");
		myRedis.put("key2", "value2");
		myRedis.put("key3", "value3");

		System.out.println(myRedis.containsKey("key1"));
		System.out.println(myRedis.keySet());
		System.out.println(myRedis.entrySet());
		System.out.println(myRedis.size());
		System.out.println(myRedis.values());
		System.out.println(myRedis.get("key3"));
		System.out.println(myRedis.containsValue("value3"));
	}
}