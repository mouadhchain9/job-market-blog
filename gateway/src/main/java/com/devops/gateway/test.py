# test_gateway.py
import requests
import time
import threading

def test_rate_limiter():
    url = "http://localhost:8085/companies"
    print(f"Testing rate limiter at {url}")
    
    successes = 0
    rate_limited = 0
    
    for i in range(1, 31):
        response = requests.get(url)
        if response.status_code == 200:
            successes += 1
            print(f"Request {i}: OK")
        elif response.status_code == 429:
            rate_limited += 1
            print(f"Request {i}: Rate Limited - {response.json().get('error')}")
        else:
            print(f"Request {i}: {response.status_code} - {response.text}")
        
        time.sleep(0.05)  # 20 requests per second
    
    print(f"\nResults: {successes} successes, {rate_limited} rate limited")

def test_circuit_breaker():
    url = "http://localhost:8085/companies/test"
    print(f"\nTesting circuit breaker (stop company service first)")
    time.sleep(5)
    
    for i in range(1, 6):
        response = requests.get(url)
        if response.status_code == 503:
            data = response.json()
            print(f"Request {i}: Circuit Breaker Active - {data.get('message')}")
        else:
            print(f"Request {i}: {response.status_code} - Service responding")
        time.sleep(1)

if __name__ == "__main__":
    print("=== Gateway Testing ===")
    test_rate_limiter()
    test_circuit_breaker()