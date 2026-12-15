"""numpy.linalg LU/QR/Cholesky 对照导出。

用法：python3 linalg_compare.py [size]
输出：JSON 格式的 numpy 分解结果，供 Java 测试对照。
"""
import numpy as np
import json
import sys

def main():
    n = int(sys.argv[1]) if len(sys.argv) > 1 else 100
    np.random.seed(42)
    
    # Random matrix for LU/QR
    a = np.random.randn(n, n)
    
    # LU decomposition (numpy doesn't have direct lu, use scipy)
    try:
        from scipy.linalg import lu
        p, l, u = lu(a)
        lu_result = {
            'P': p.tolist(),
            'L': l.tolist(),
            'U': u.tolist()
        }
    except ImportError:
        lu_result = None
    
    # QR decomposition
    q, r = np.linalg.qr(a)
    qr_result = {
        'Q': q.tolist(),
        'R': r.tolist()
    }
    
    # Cholesky (symmetric positive definite)
    b = np.random.randn(n, n)
    spd = b @ b.T + n * np.eye(n)
    l_chol = np.linalg.cholesky(spd)
    chol_result = {
        'L': l_chol.tolist(),
        'input': spd.tolist()
    }
    
    result = {
        'size': n,
        'lu': lu_result,
        'qr': qr_result,
        'cholesky': chol_result
    }
    
    print(json.dumps(result))

if __name__ == '__main__':
    main()
