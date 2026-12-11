#include <omp.h>
#include <stdio.h>

int main(int c, char **v) {

#pragma omp parallel for
    for (int i = 0; i < 4; ++i)
      printf("test, iteration: %d, thread: %d\n", i, omp_get_thread_num());
  return 0;
}

// gcc -fopenmp test.c -o test
// OMP_NUM_THREADS=2 ./test